import http from 'k6/http';
import { check, group, sleep } from 'static/k6';
import { Trend, Counter } from 'k6/metrics';

// Custom metrics for signature operations
const signByIdTrend = new Trend('sign_by_id_duration');
const signByEmailTrend = new Trend('sign_by_email_duration');
const signByDeptTrend = new Trend('sign_by_dept_duration');
const signDocumentTrend = new Trend('sign_document_duration');
const createWorkflowTrend = new Trend('create_workflow_duration');
const adminLoginTrend = new Trend('admin_login_duration');
const createUserTrend = new Trend('create_user_duration');
const uploadDocumentTrend = new Trend('upload_document_duration');

// Error counters
const errorCounter = new Counter('test_errors');
const serverErrorCounter = new Counter('server_errors');
const cleanupFailureCounter = new Counter('cleanup_failures');

// Base URLs
const USERS_BASE_URL = 'http://localhost:8080/api/users';
const SIGN_BASE_URL = 'http://localhost:8080/api/sign';
const DOCUMENTS_BASE_URL = 'http://localhost:8080/api/documents';

export const options = {
    stages: [
        { duration: '15s', target: 1 },
        { duration: '30s', target: 2 },
        { duration: '30s', target: 2 },
        { duration: '15s', target: 0 },
    ],
    thresholds: {
        http_req_duration: ['p(95)<6000'],
        http_req_failed: ['rate<0.40'],
        test_errors: ['count<30'],
        server_errors: ['count<10'],
        cleanup_failures: ['count<5'], // New threshold for cleanup issues
    },
};

// Departments enum
const DEPARTMENTS = ['FINANCIAL', 'LEGAL'];

// Helper function to generate unique data
function generateUniqueData() {
    const timestamp = Date.now();
    const randomSuffix = Math.random().toString(36).substring(2, 10);
    const vuIteration = `${__VU}_${__ITER}`;
    const uniqueId = `${timestamp}_${vuIteration}_${randomSuffix}`;

    const phoneBase = (timestamp + Math.floor(Math.random() * 1000)).toString().slice(-9);
    const phoneNumber = `1${phoneBase}`;

    const basePassword = 'SecurePass123!@#';
    const password = basePassword + uniqueId.substring(0, 6);

    return {
        email: `testuser_${uniqueId}@testdomain${__VU}.com`,
        phoneNumber: phoneNumber,
        userId: `user_${uniqueId}`,
        uniqueId: uniqueId,
        password: password,
        department: DEPARTMENTS[Math.floor(Math.random() * DEPARTMENTS.length)]
    };
}

// Enhanced headers with JWT token support
function createAuthHeaders(token, contentType = 'application/json') {
    const headers = {
        'Content-Type': contentType,
        'Accept': 'application/json',
        'User-Agent': 'k6-signature-test/1.0'
    };

    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    return headers;
}

// Safe JSON parsing with error handling
function safeJsonParse(response, context = '') {
    try {
        if (!response || !response.body) {
            console.error(`❌ ${context}: No response body (Status: ${response?.status})`);
            errorCounter.add(1);
            return null;
        }

        if (response.body.trim().startsWith('<')) {
            console.error(`❌ ${context}: Received HTML instead of JSON (Status: ${response.status})`);
            if (response.status >= 500) {
                serverErrorCounter.add(1);
            }
            errorCounter.add(1);
            return null;
        }

        if (response.body.trim() === '') {
            console.error(`❌ ${context}: Empty response body (Status: ${response.status})`);
            errorCounter.add(1);
            return null;
        }

        return response.json();
    } catch (e) {
        console.error(`❌ JSON parse error in ${context}: ${e.message}`);
        console.error(`Status: ${response.status}, Body preview: ${response.body.substring(0, 200)}`);
        errorCounter.add(1);
        return null;
    }
}

// Retry helper for server errors
function retryRequest(requestFunc, maxRetries = 2, delayMs = 1000) {
    for (let i = 0; i <= maxRetries; i++) {
        const response = requestFunc();
        if (response.status < 500) {
            return response;
        }
        if (i < maxRetries) {
            console.log(`Retry ${i + 1}/${maxRetries} after ${delayMs}ms delay`);
            sleep(delayMs / 1000);
        }
    }
    return requestFunc();
}

// Mock document upload (since we need documents to sign)
function uploadMockDocument(adminToken) {
    const mockDocumentData = {
        title: `Test Document ${Date.now()}`,
        description: 'Test document for signature workflow',
        department: DEPARTMENTS[Math.floor(Math.random() * DEPARTMENTS.length)]
    };

    const uploadRes = http.post(
        `${DOCUMENTS_BASE_URL}/upload`,
        JSON.stringify(mockDocumentData),
        {
            headers: createAuthHeaders(adminToken),
            timeout: '15s'
        }
    );

    uploadDocumentTrend.add(uploadRes.timings.duration);
    const uploadData = safeJsonParse(uploadRes, 'document upload');

    if (uploadRes.status === 201 && uploadData && uploadData.documentId) {
        return uploadData.documentId;
    } else {
        console.log(`⚠️ Document upload failed, using mock ID`);
        return Math.floor(Math.random() * 1000) + 1;
    }
}

// Enhanced user cleanup with multiple strategies
function cleanupUser(userInfo, adminToken, index) {
    const strategies = [
        // Strategy 1: Delete by ID if available
        () => userInfo.id ? http.del(
            `${USERS_BASE_URL}/delete?userId=${userInfo.id}`,
            null,
            { headers: createAuthHeaders(adminToken), timeout: '15s' }
        ) : null,

        // Strategy 2: Delete by email
        () => http.del(
            `${USERS_BASE_URL}/delete?userId=${encodeURIComponent(userInfo.email)}`,
            null,
            { headers: createAuthHeaders(adminToken), timeout: '15s' }
        ),

        // Strategy 3: Try different endpoint format
        () => http.del(
            `${USERS_BASE_URL}/${userInfo.id || encodeURIComponent(userInfo.email)}`,
            null,
            { headers: createAuthHeaders(adminToken), timeout: '15s' }
        ),

        // Strategy 4: POST to delete endpoint (some APIs use POST for delete)
        () => http.post(
            `${USERS_BASE_URL}/delete`,
            JSON.stringify({ userId: userInfo.id, email: userInfo.email }),
            { headers: createAuthHeaders(adminToken), timeout: '15s' }
        )
    ];

    for (let i = 0; i < strategies.length; i++) {
        const strategy = strategies[i];
        if (!strategy) continue; // Skip null strategies

        console.log(`🗑️ VU ${__VU}: Cleanup strategy ${i + 1} for user: ${userInfo.email}`);

        try {
            const deleteRes = strategy();

            // Success conditions
            if (deleteRes.status === 200 || deleteRes.status === 204) {
                console.log(`✅ VU ${__VU}: Successfully deleted user ${userInfo.email} (strategy ${i + 1})`);
                return true;
            }

            // Already deleted conditions
            if (deleteRes.status === 404 || deleteRes.status === 410) {
                console.log(`ℹ️ VU ${__VU}: User ${userInfo.email} not found (may be already deleted)`);
                return true;
            }

            // Log other responses for debugging
            console.log(`⚠️ VU ${__VU}: Strategy ${i + 1} returned ${deleteRes.status}: ${deleteRes.body?.substring(0, 100)}`);

            // Don't try more strategies if we get server errors
            if (deleteRes.status >= 500) {
                break;
            }

        } catch (error) {
            console.error(`❌ VU ${__VU}: Strategy ${i + 1} failed with error: ${error.message}`);
        }

        sleep(0.5); // Brief delay between strategies
    }

    console.error(`❌ VU ${__VU}: All cleanup strategies failed for user ${userInfo.email}`);
    cleanupFailureCounter.add(1);
    return false;
}

export default function () {
    let adminToken = '';
    let userToken = '';
    let createdUsers = [];
    let documentId = null;
    let testUserId = null;

    const userData = generateUniqueData();
    const adminEmail = 'admin@docusense.com';
    const adminPassword = 'b';

    console.log(`🆔 VU ${__VU} Iteration ${__ITER}: Starting signature workflow test`);

    // Phase 1: Admin Authentication
    group('Phase 1: Admin Authentication', () => {
        console.log(`🔑 VU ${__VU}: Admin login attempt`);

        const loginPayload = `email=${encodeURIComponent(adminEmail)}&password=${encodeURIComponent(adminPassword)}`;
        const loginRes = retryRequest(() =>
            http.post(`${USERS_BASE_URL}/login`, loginPayload, {
                headers: createAuthHeaders(null, 'application/x-www-form-urlencoded'),
                timeout: '30s'
            })
        );

        adminLoginTrend.add(loginRes.timings.duration);
        const loginData = safeJsonParse(loginRes, `VU ${__VU} admin login`);

        const loginSuccess = check(loginRes, {
            'admin login status is 200': (r) => r.status === 200,
            'admin login successful': (r) => loginData && loginData.success === true,
            'admin token present': (r) => loginData && loginData.token,
        });

        if (loginSuccess && loginData && loginData.token) {
            adminToken = loginData.token;
            console.log(`✅ VU ${__VU}: Admin login successful`);
        } else {
            console.error(`❌ VU ${__VU}: Admin login failed - aborting test`);
            errorCounter.add(1);
            return;
        }

        sleep(0.5);
    });

    if (!adminToken) return;

    // Phase 2: Test User Creation
    group('Phase 2: Test User Creation', () => {
        console.log(`👤 VU ${__VU}: Creating test user: ${userData.email}`);

        const createUserPayload = {
            email: userData.email,
            firstName: `TestUser_${userData.uniqueId.substring(0, 8)}`,
            surname: `Surname_${__VU}_${__ITER}`,
            password: userData.password,
            confirmPassword: userData.password,
            dept: userData.department,
            phoneNumber: userData.phoneNumber,
            officeLocation: 'Test Office',
            companyRole: 'Test Role',
        };

        const createRes = retryRequest(() =>
            http.post(
                `${USERS_BASE_URL}/create`,
                JSON.stringify(createUserPayload),
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '15s'
                }
            )
        );

        createUserTrend.add(createRes.timings.duration);
        const createData = safeJsonParse(createRes, `VU ${__VU} user creation`);

        const userSuccess = check(createRes, {
            'user creation status is 201': (r) => r.status === 201,
            'user creation successful': (r) => createData && createData.success === true,
        });

        if (userSuccess && createRes.status === 201) {
            createdUsers.push({
                email: userData.email,
                id: null
            });
            console.log(`✅ VU ${__VU}: Test user created successfully`);
        } else {
            console.error(`❌ VU ${__VU}: Test user creation failed`);
            return;
        }

        sleep(1);
    });

    // Phase 3: Get User ID and Login
    group('Phase 3: User Setup', () => {
        console.log(`🔍 VU ${__VU}: Getting user details for ${userData.email}`);

        const getUsersRes = retryRequest(() =>
            http.get(`${USERS_BASE_URL}`, {
                headers: createAuthHeaders(adminToken),
                timeout: '10s'
            })
        );

        const getUsersData = safeJsonParse(getUsersRes, `VU ${__VU} get users`);

        if (getUsersData && getUsersData.users && Array.isArray(getUsersData.users)) {
            const createdUser = getUsersData.users.find(user => user.email === userData.email);
            if (createdUser && createdUser.id) {
                testUserId = createdUser.id;
                if (createdUsers.length > 0) {
                    createdUsers[createdUsers.length - 1].id = testUserId;
                }
                console.log(`✅ VU ${__VU}: Found user ID: ${testUserId}`);
            }
        }

        sleep(0.5);

        // User login for JWT token
        console.log(`🔑 VU ${__VU}: User login attempt`);

        const loginPayload = `email=${encodeURIComponent(userData.email)}&password=${encodeURIComponent(userData.password)}`;
        const loginRes = retryRequest(() =>
            http.post(`${USERS_BASE_URL}/login`, loginPayload, {
                headers: createAuthHeaders(null, 'application/x-www-form-urlencoded'),
                timeout: '30s'
            })
        );

        const loginData = safeJsonParse(loginRes, `VU ${__VU} user login`);

        const loginSuccess = check(loginRes, {
            'user login status is 200': (r) => r.status === 200,
            'user login successful': (r) => loginData && loginData.success === true,
            'user token present': (r) => loginData && loginData.token,
        });

        if (loginSuccess && loginData && loginData.token) {
            userToken = loginData.token;
            console.log(`✅ VU ${__VU}: User login successful`);
        } else {
            console.log(`⚠️ VU ${__VU}: User login failed, continuing with admin token`);
        }

        sleep(0.5);
    });

    // Phase 4: Document Setup
    group('Phase 4: Document Setup', () => {
        console.log(`📄 VU ${__VU}: Setting up test document`);

        documentId = uploadMockDocument(adminToken);
        console.log(`📄 VU ${__VU}: Using document ID: ${documentId}`);

        sleep(0.5);
    });

    // Phase 5: Create Workflow Test
    group('Phase 5: Create Workflow Test', () => {
        if (!documentId || !testUserId) {
            console.log(`⚠️ VU ${__VU}: Skipping workflow creation - missing document ID: ${documentId}, user ID: ${testUserId}`);
            documentId = documentId || 1;
            testUserId = testUserId || 1;
        }

        console.log(`🔄 VU ${__VU}: Creating workflow for document ${documentId} and user ${testUserId}`);

        const workflowRes = retryRequest(() =>
            http.put(
                `${SIGN_BASE_URL}/workflow/${documentId}/test/${testUserId}`,
                null,
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '15s'
                }
            )
        );

        createWorkflowTrend.add(workflowRes.timings.duration);

        check(workflowRes, {
            'create workflow not server error': (r) => r.status < 500,
            'create workflow has response': (r) => r.body && r.body.length > 0,
        });

        if (workflowRes.status === 200) {
            console.log(`✅ VU ${__VU}: Workflow created successfully - ${workflowRes.body}`);
        } else {
            console.log(`⚠️ VU ${__VU}: Workflow creation status: ${workflowRes.status} - ${workflowRes.body}`);
        }

        sleep(1);
    });

    // Phase 6: Signature Operations Testing
    group('Phase 6: Signature Operations', () => {
        if (!documentId || !testUserId) {
            console.log(`⚠️ VU ${__VU}: Skipping signature tests - missing document or user ID`);
            return;
        }

        // Test 1: Sign by ID
        console.log(`✍️ VU ${__VU}: Testing sign by ID`);
        const signByIdRes = retryRequest(() =>
            http.post(
                `${SIGN_BASE_URL}/${documentId}?userId=${testUserId}`,
                null,
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '10s'
                }
            )
        );

        signByIdTrend.add(signByIdRes.timings.duration);

        check(signByIdRes, {
            'sign by id status check': (r) => r.status === 200 || r.status === 404 || r.status === 406,
            'sign by id not server error': (r) => r.status < 500,
        });

        console.log(`📝 VU ${__VU}: Sign by ID result: ${signByIdRes.status}`);
        sleep(0.5);

        // Test 2: Sign by Email (deprecated)
        console.log(`✍️ VU ${__VU}: Testing sign by email`);
        const signByEmailRes = retryRequest(() =>
            http.post(
                `${SIGN_BASE_URL}/${documentId}/email?email=${encodeURIComponent(userData.email)}`,
                null,
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '10s'
                }
            )
        );

        signByEmailTrend.add(signByEmailRes.timings.duration);

        check(signByEmailRes, {
            'sign by email status check': (r) => r.status === 200 || r.status === 404 || r.status === 406,
            'sign by email not server error': (r) => r.status < 500,
        });

        console.log(`📝 VU ${__VU}: Sign by email result: ${signByEmailRes.status}`);
        sleep(0.5);

        // Test 3: Sign by Department (deprecated)
        console.log(`✍️ VU ${__VU}: Testing sign by department`);
        const signByDeptRes = retryRequest(() =>
            http.post(
                `${SIGN_BASE_URL}/${documentId}/dept?userId=${testUserId}`,
                null,
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '10s'
                }
            )
        );

        signByDeptTrend.add(signByDeptRes.timings.duration);

        check(signByDeptRes, {
            'sign by dept status check': (r) => r.status === 200 || r.status === 404 || r.status === 406,
            'sign by dept not server error': (r) => r.status < 500,
        });

        console.log(`📝 VU ${__VU}: Sign by department result: ${signByDeptRes.status}`);
        sleep(0.5);

        // Test 4: Sign Document with JWT (main endpoint)
        if (userToken) {
            console.log(`✍️ VU ${__VU}: Testing sign document with JWT`);

            const signDocumentRes = retryRequest(() =>
                http.post(
                    `${SIGN_BASE_URL}/this`,
                    `docuId=${documentId}&sign=true`,
                    {
                        headers: createAuthHeaders(userToken, 'application/x-www-form-urlencoded'),
                        timeout: '10s'
                    }
                )
            );

            signDocumentTrend.add(signDocumentRes.timings.duration);

            check(signDocumentRes, {
                'sign document status check': (r) => r.status === 200 || r.status === 400 || r.status === 404,
                'sign document not server error': (r) => r.status < 500,
            });

            console.log(`📝 VU ${__VU}: Sign document result: ${signDocumentRes.status}`);

            if (signDocumentRes.status === 200) {
                console.log(`✅ VU ${__VU}: Document signed successfully: ${signDocumentRes.body}`);
            }

            sleep(0.5);

            // Test rejecting
            console.log(`✍️ VU ${__VU}: Testing document rejection`);
            const rejectDocumentRes = retryRequest(() =>
                http.post(
                    `${SIGN_BASE_URL}/this`,
                    `docuId=${documentId}&sign=false`,
                    {
                        headers: createAuthHeaders(userToken, 'application/x-www-form-urlencoded'),
                        timeout: '10s'
                    }
                )
            );

            check(rejectDocumentRes, {
                'reject document status check': (r) => r.status === 400 || r.status === 404,
                'reject document not server error': (r) => r.status < 500,
            });

            console.log(`📝 VU ${__VU}: Reject document result: ${rejectDocumentRes.status}`);
            sleep(0.5);
        }
    });

    // Phase 7: Error Handling Tests (IMPROVED)
    group('Phase 7: Error Handling Tests', () => {
        // Test with invalid document ID
        console.log(`🧪 VU ${__VU}: Testing with invalid document ID`);
        const invalidDocRes = http.post(
            `${SIGN_BASE_URL}/99999?userId=${testUserId || 1}`,
            null,
            {
                headers: createAuthHeaders(adminToken),
                timeout: '10s'
            }
        );

        check(invalidDocRes, {
            'invalid document returns 404': (r) => r.status === 404,
            'invalid document error message': (r) => r.body.includes('File not found'),
        });

        sleep(0.3);

        // Test with invalid user ID
        console.log(`🧪 VU ${__VU}: Testing with invalid user ID`);
        const invalidUserRes = http.post(
            `${SIGN_BASE_URL}/${documentId || 1}?userId=99999`,
            null,
            {
                headers: createAuthHeaders(adminToken),
                timeout: '10s'
            }
        );

        check(invalidUserRes, {
            'invalid user returns error': (r) => r.status === 406 || r.status === 404,
            'invalid user has error message': (r) => r.body.includes('User not found') || r.body.includes('not found'),
        });

        sleep(0.3);

        // IMPROVED: Test unauthorized request with better debugging
        console.log(`🧪 VU ${__VU}: Testing unauthorized request (missing token)`);
        const unauthorizedRes = http.post(
            `${SIGN_BASE_URL}/this`,
            `docuId=${documentId || 1}&sign=true`,
            {
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'Accept': 'application/json'
                    // Intentionally no Authorization header
                },
                timeout: '10s'
            }
        );

        // Log response details for debugging - THIS IS CRUCIAL
        console.log(`🔴 VU ${__VU}: Unauthorized test raw response - Status: ${unauthorizedRes.status}, Body: "${unauthorizedRes.body}", Headers: ${JSON.stringify(unauthorizedRes.headers)}`);

        // More comprehensive check based on common API patterns and your server's code
        const unauthorizedCheck = check(unauthorizedRes, {
            // As per your Java code, it should return 401
            'unauthorized returns 401': (r) => r.status === 401,
            'unauthorized body is "Not logged in"': (r) => r.body === 'Not logged in',
            'unauthorized not server error': (r) => r.status < 500,
        });

        if (!unauthorizedCheck) {
            console.error(`❌ VU ${__VU}: Unexpected unauthorized response: Status ${unauthorizedRes.status} - ${unauthorizedRes.body}`);
            errorCounter.add(1); // Increment error counter for unexpected behavior
        }

        sleep(0.3);

        // Test invalid parameters
        if (userToken) {
            console.log(`🧪 VU ${__VU}: Testing invalid parameters`);
            const invalidParamsRes = http.post(
                `${SIGN_BASE_URL}/this`,
                `docuId=invalid&sign=maybe`,
                {
                    headers: createAuthHeaders(userToken, 'application/x-www-form-urlencoded'),
                    timeout: '10s'
                }
            );

            check(invalidParamsRes, {
                'invalid params status check': (r) => r.status === 406 || r.status === 400,
                'invalid params not server error': (r) => r.status < 500,
            });

            console.log(`🔍 VU ${__VU}: Invalid params test - Status: ${invalidParamsRes.status}`);
        }

        sleep(0.3);
    });

    // Phase 8: Enhanced Cleanup
    group('Phase 8: Cleanup', () => {
        console.log(`🗑️ VU ${__VU}: Starting cleanup for ${createdUsers.length} users`);

        createdUsers.forEach((userInfo, index) => {
            const success = cleanupUser(userInfo, adminToken, index);

            // Add detailed check for cleanup success
            check({ success }, {
                [`cleanup user ${index + 1} successful`]: (data) => data.success === true,
            });

            sleep(1); // Pause between cleanup operations
        });

        console.log(`🗑️ VU ${__VU}: Cleanup phase completed`);
    });

    console.log(`🏁 VU ${__VU} Iteration ${__ITER}: Signature workflow test completed`);
    sleep(0.5);
}