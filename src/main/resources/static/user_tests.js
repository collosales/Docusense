import http from 'k6/http';
import { check, group, sleep } from 'k6';
import { Trend } from 'k6/metrics';

// Custom metrics
const createUserTrend = new Trend('create_user_duration');
const adminLoginTrend = new Trend('admin_login_duration');
const userLoginTrend = new Trend('user_login_duration');

// Base URLs
const USERS_BASE_URL = 'http://localhost:8080/api/users';
const DOCS_BASE_URL = 'http://localhost:8080/api/documents';

export const options = {
    stages: [
        { duration: '10s', target: 2 },
        { duration: '20s', target: 2 },
        { duration: '10s', target: 0 },
    ],
    thresholds: {
        http_req_duration: ['p(95)<5000'],
        http_req_failed: ['rate<0.1'],
    },
};

// Helper function to generate unique identifiers
function generateUniqueData() {
    const timestamp = Date.now();
    const randomSuffix = Math.random().toString(36).substring(2, 8);
    const vuIteration = `${__VU}_${__ITER}`;
    const uniqueId = `${timestamp}_${vuIteration}_${randomSuffix}`;

    return {
        email: `testuser_${uniqueId}@example.com`,
        phoneNumber: `1${timestamp.toString().slice(-9)}`, // Ensures 10-digit phone number
        userId: `user_${uniqueId}`,
        uniqueId: uniqueId
    };
}

// Helper function to create headers with JWT
function createAuthHeaders(token, contentType = 'application/json') {
    const headers = {
        'Content-Type': contentType,
        'Accept': 'application/json', // Explicitly request JSON
    };

    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    return headers;
}

// Helper function to safely parse JSON
function safeJsonParse(response, context = '') {
    try {
        if (!response || !response.body) {
            console.error(`❌ ${context}: No response body`);
            return null;
        }

        // Check if response is HTML (error page)
        if (response.body.trim().startsWith('<')) {
            console.error(`❌ ${context}: Received HTML instead of JSON`);
            console.error(`Status: ${response.status}`);
            console.error(`Headers: ${JSON.stringify(response.headers)}`);
            console.error(`Body preview: ${response.body.substring(0, 200)}`);
            return null;
        }

        return response.json();
    } catch (e) {
        console.error(`❌ JSON parse error in ${context}: ${e.message}`);
        console.error(`Status: ${response.status}`);
        console.error(`Headers: ${JSON.stringify(response.headers)}`);
        console.error(`Body preview: ${response.body.substring(0, 500)}`);
        return null;
    }
}

// Debug function to validate JWT token format
function validateJwtToken(token, context) {
    if (!token) {
        console.error(`❌ ${context}: Token is null or empty`);
        return false;
    }

    const parts = token.split('.');
    if (parts.length !== 3) {
        console.error(`❌ ${context}: Token doesn't have 3 parts (has ${parts.length})`);
        return false;
    }

    console.log(`✅ ${context}: Token format is valid`);
    return true;
}

function logResponseDetails(response, context) {
    console.log(`🔍 ${context} Response Details:`);
    console.log(`   Status: ${response.status}`);
    console.log(`   Content-Type: ${response.headers['Content-Type']}`);
    console.log(`   Body Length: ${response.body.length}`);
    console.log(`   Body Preview: ${response.body.substring(0, 200)}`);
}

export default function () {
    let adminToken = '';
    let userToken = '';

    // Generate unique data for this iteration
    const uniqueData = generateUniqueData();
    const testUserEmail = uniqueData.email;
    const testUserPhone = uniqueData.phoneNumber;
    const testUserId = uniqueData.userId;

    const testUserPassword = 'TestPassword123!';
    const adminEmail = 'admin@docusense.com';
    const adminPassword = 'b';

    console.log(`🆔 VU ${__VU} Iteration ${__ITER}: Generated unique data:`);
    console.log(`   Email: ${testUserEmail}`);
    console.log(`   Phone: ${testUserPhone}`);
    console.log(`   User ID: ${testUserId}`);

    // Admin Operations
    group('Admin Operations', () => {
        // Admin Login
        group('Admin Login', () => {
            console.log(`🔑 VU ${__VU}: Admin login attempt`);

            const loginPayload = `email=${encodeURIComponent(adminEmail)}&password=${encodeURIComponent(adminPassword)}`;
            const loginParams = {
                headers: createAuthHeaders(null, 'application/x-www-form-urlencoded'),
            };

            const loginRes = http.post(`${USERS_BASE_URL}/login`, loginPayload, loginParams);
            adminLoginTrend.add(loginRes.timings.duration);

            logResponseDetails(loginRes, `VU ${__VU} admin login`);

            const loginData = safeJsonParse(loginRes, `VU ${__VU} admin login`);

            const success = check(loginRes, {
                'admin login status is 200': (r) => r.status === 200,
                'admin login response is JSON': (r) => loginData !== null,
                'admin login successful': (r) => loginData && loginData.success === true,
                'admin token present': (r) => loginData && loginData.token,
            });

            if (success && loginData && loginData.token) {
                adminToken = loginData.token;
                console.log(`✅ VU ${__VU}: Admin login successful`);

                // Validate the JWT token format
                if (!validateJwtToken(adminToken, `VU ${__VU} admin token`)) {
                    adminToken = ''; // Reset if invalid
                }
            } else {
                console.error(`❌ VU ${__VU}: Admin login failed`);
                if (loginData) {
                    console.error(`Response: ${JSON.stringify(loginData)}`);
                }
            }

            sleep(1);
        });

        // Create User (only if admin token available)
        if (adminToken) {
            group('Create User', () => {
                console.log(`👤 VU ${__VU}: Creating user: ${testUserEmail}`);

                const createUserPayload = {
                    email: testUserEmail,
                    firstName: `Test_${uniqueData.uniqueId.substring(0, 8)}`, // Unique first name
                    surname: `User_${__VU}_${__ITER}`, // Unique surname
                    password: testUserPassword,
                    confirmPassword: testUserPassword,
                    dept: 'LEGAL',
                    phoneNumber: testUserPhone,
                    officeLocation: 'HQ',
                    companyRole: 'Software Engineer',
                    // If your API supports custom user ID, uncomment below:
                    // userId: testUserId,
                };

                const createHeaders = createAuthHeaders(adminToken);
                const createRes = http.post(
                    `${USERS_BASE_URL}/create`,
                    JSON.stringify(createUserPayload),
                    { headers: createHeaders }
                );
                createUserTrend.add(createRes.timings.duration);

                logResponseDetails(createRes, `VU ${__VU} user creation`);

                const createData = safeJsonParse(createRes, `VU ${__VU} user creation`);

                // Debug: Show the actual token being used
                console.log(`🔑 VU ${__VU}: Using admin token: ${adminToken.substring(0, 20)}...`);

                const success = check(createRes, {
                    'user creation status is 201': (r) => r.status === 201,
                    'user creation response is JSON': (r) => createData !== null,
                    'user creation response not HTML': (r) => !r.body.trim().startsWith('<'),
                    'user creation successful': (r) => {
                        if (createData) {
                            return createData.success === true;
                        }
                        return false;
                    },
                    'created user email matches': (r) => createData && createData.userEmail === testUserEmail,
                    'user has unique email': (r) => testUserEmail.includes(uniqueData.uniqueId),
                    'user has unique phone': (r) => testUserPhone.length === 10 && testUserPhone !== '1234567890',
                });

                if (success) {
                    console.log(`✅ VU ${__VU}: User created successfully with unique data`);
                    console.log(`   📧 Email: ${testUserEmail}`);
                    console.log(`   📱 Phone: ${testUserPhone}`);
                    // Add a delay to ensure user is fully created
                    sleep(2);
                } else {
                    console.error(`❌ VU ${__VU}: User creation failed`);
                    if (createData) {
                        console.error(`Response: ${JSON.stringify(createData)}`);
                    }
                    // Don't attempt user login if creation failed
                    return;
                }

                sleep(1);
            });
        } else {
            console.warn(`⚠️ VU ${__VU}: No admin token, skipping user creation`);
            return; // Skip user operations if no admin token
        }
    });

    // User Operations (only if user was created)
    if (adminToken) {
        group('User Operations', () => {
            // User Login
            group('User Login', () => {
                console.log(`🔑 VU ${__VU}: User login attempt for: ${testUserEmail}`);

                const loginPayload = `email=${encodeURIComponent(testUserEmail)}&password=${encodeURIComponent(testUserPassword)}`;
                const loginParams = {
                    headers: createAuthHeaders(null, 'application/x-www-form-urlencoded'),
                };

                const loginRes = http.post(`${USERS_BASE_URL}/login`, loginPayload, loginParams);
                userLoginTrend.add(loginRes.timings.duration);

                logResponseDetails(loginRes, `VU ${__VU} user login`);

                const loginData = safeJsonParse(loginRes, `VU ${__VU} user login`);

                const success = check(loginRes, {
                    'user login status is 200': (r) => r.status === 200,
                    'user login response is JSON': (r) => loginData !== null,
                    'user login successful': (r) => loginData && loginData.success === true,
                    'user token present': (r) => loginData && loginData.token,
                });

                if (success && loginData && loginData.token) {
                    userToken = loginData.token;
                    console.log(`✅ VU ${__VU}: User login successful for ${testUserEmail}`);
                } else {
                    console.error(`❌ VU ${__VU}: User login failed for ${testUserEmail}`);
                    if (loginData) {
                        console.error(`Response: ${JSON.stringify(loginData)}`);
                    }
                }

                sleep(1);
            });

            // Auth Status Check (only if user token available)
            if (userToken) {
                group('Auth Status Check', () => {
                    console.log(`🔍 VU ${__VU}: Checking auth status for ${testUserEmail}`);

                    const authHeaders = createAuthHeaders(userToken);
                    const authRes = http.get(`${USERS_BASE_URL}/auth-status`, { headers: authHeaders });

                    logResponseDetails(authRes, `VU ${__VU} auth status`);

                    const authData = safeJsonParse(authRes, `VU ${__VU} auth status`);

                    const success = check(authRes, {
                        'auth status is 200': (r) => r.status === 200,
                        'auth status response is JSON': (r) => authData !== null,
                        'auth status authenticated': (r) => authData && authData.authenticated === true,
                    });

                    if (success) {
                        console.log(`✅ VU ${__VU}: Auth status check successful for ${testUserEmail}`);
                    } else {
                        console.error(`❌ VU ${__VU}: Auth status check failed for ${testUserEmail}`);
                    }

                    sleep(1);
                });

                // Optional: Test document operations
                group('Document Operations', () => {
                    console.log(`📄 VU ${__VU}: Testing document list for ${testUserEmail}`);

                    const docHeaders = createAuthHeaders(userToken);
                    const docRes = http.get(`${DOCS_BASE_URL}`, { headers: docHeaders });

                    logResponseDetails(docRes, `VU ${__VU} document list`);

                    const docData = safeJsonParse(docRes, `VU ${__VU} document list`);

                    const success = check(docRes, {
                        'document list status is 200': (r) => r.status === 200,
                        'document list response is JSON': (r) => docData !== null,
                        'document list is array': (r) => docData && Array.isArray(docData),
                    });

                    if (success) {
                        console.log(`✅ VU ${__VU}: Document list successful for ${testUserEmail}`);
                    } else {
                        console.error(`❌ VU ${__VU}: Document list failed for ${testUserEmail}`);
                    }

                    sleep(1);
                });
            } else {
                console.warn(`⚠️ VU ${__VU}: No user token, skipping auth status check`);
            }
        });
    }

    sleep(1);
}