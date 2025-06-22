import http from 'k6/http';
import { check, group, sleep } from 'static/k6';
import { Trend, Counter } from 'k6/metrics';

// Custom metrics
const createUserTrend = new Trend('create_user_duration');
const adminLoginTrend = new Trend('admin_login_duration');
const userLoginTrend = new Trend('user_login_duration');
const deleteUserTrend = new Trend('delete_user_duration');
const promoteUserTrend = new Trend('promote_user_duration');
const demoteUserTrend = new Trend('demote_user_duration');
const registerUserTrend = new Trend('register_user_duration');
const checkEmailTrend = new Trend('check_email_duration');
const getAllUsersTrend = new Trend('get_all_users_duration');

// Error counters for debugging
const errorCounter = new Counter('test_errors');
const serverErrorCounter = new Counter('server_errors');

// Base URLs
const USERS_BASE_URL = 'http://localhost:8080/api/users';

export const options = {
    stages: [
        { duration: '10s', target: 1 }, // Start with 1 user
        { duration: '20s', target: 2 }, // Gradually increase
        { duration: '20s', target: 2 }, // Hold at 2 users
        { duration: '10s', target: 0 }, // Ramp down
    ],
    thresholds: {
        http_req_duration: ['p(95)<5000'], // Reduced from 8000ms
        http_req_failed: ['rate<0.50'],    // At least half of requests should succeed
        test_errors: ['count<20'],          // Max 20 test errors
        server_errors: ['count<5'],         // Max 5 server errors
    },
};

// Departments enum
const DEPARTMENTS = ['FINANCIAL', 'LEGAL'];

// Helper function with better uniqueness guarantee
function generateUniqueData() {
    const timestamp = Date.now();
    const randomSuffix = Math.random().toString(36).substring(2, 10);
    const vuIteration = `${__VU}_${__ITER}`;
    const uniqueId = `${timestamp}_${vuIteration}_${randomSuffix}`;

    // Generate truly unique 10-digit phone number
    const phoneBase = (timestamp + Math.floor(Math.random() * 1000)).toString().slice(-9);
    const phoneNumber = `1${phoneBase}`;

    // Stronger password generation with more entropy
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

// Enhanced headers with better error handling
function createAuthHeaders(token, contentType = 'application/json') {
    const headers = {
        'Content-Type': contentType,
        'Accept': 'application/json',
        'User-Agent': 'k6-load-test/1.0'
    };

    if (token) {
        headers['Authorization'] = `Bearer ${token}`;
    }

    return headers;
}

// Enhanced JSON parsing with better error reporting
function safeJsonParse(response, context = '') {
    try {
        if (!response || !response.body) {
            console.error(`❌ ${context}: No response body (Status: ${response?.status})`);
            errorCounter.add(1);
            return null;
        }

        // Check for HTML error pages
        if (response.body.trim().startsWith('<')) {
            console.error(`❌ ${context}: Received HTML instead of JSON (Status: ${response.status})`);
            if (response.status >= 500) {
                serverErrorCounter.add(1);
            }
            errorCounter.add(1);
            return null;
        }

        // Check for empty response
        if (response.body.trim() === '') {
            console.error(`❌ ${context}: Empty response body (Status: ${response.status})`);
            errorCounter.add(1);
            return null;
        }

        return response.json();
    } catch (e) {
        console.error(`❌ JSON parse error in ${context}: ${e.message}`);
        console.error(`Status: ${response.status}, Content-Type: ${response.headers['Content-Type']}`);
        console.error(`Body preview: ${response.body.substring(0, 200)}`);
        errorCounter.add(1);
        return null;
    }
}

// Enhanced password validation
function validatePasswordStrength(password) {
    if (!password || password.length < 12) return false;

    const hasUpper = /[A-Z]/.test(password);
    const hasLower = /[a-z]/.test(password);
    const hasDigit = /\d/.test(password);
    const hasSpecial = /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password);
    const noRepeated = !/(.)\1{2,}/.test(password);

    const commonPasswords = ['password', '123456', '12345678', 'qwerty', 'abc123'];
    const notCommon = !commonPasswords.some(common =>
        password.toLowerCase().includes(common.toLowerCase())
    );

    return hasUpper && hasLower && hasDigit && hasSpecial && noRepeated && notCommon;
}

// Helper function to wait and retry on failure
function retryRequest(requestFunc, maxRetries = 2, delayMs = 1000) {
    for (let i = 0; i <= maxRetries; i++) {
        const response = requestFunc();

        if (response.status < 500) {
            return response; // Return on success or client error
        }

        if (i < maxRetries) {
            console.log(`Retry ${i + 1}/${maxRetries} after ${delayMs}ms delay`);
            sleep(delayMs / 1000);
        }
    }

    return requestFunc(); // Final attempt
}

export default function () {
    let adminToken = '';
    let createdUsers = [];

    // Generate unique data for this iteration with better collision avoidance
    const userData1 = generateUniqueData();
    sleep(0.1); // Small delay to ensure timestamp difference
    const userData2 = generateUniqueData();
    sleep(0.1);
    const userData3 = generateUniqueData();

    const adminEmail = 'admin@docusense.com';
    const adminPassword = 'b';

    console.log(`🆔 VU ${__VU} Iteration ${__ITER}: Starting test`);

    // Phase 1: Admin Authentication with retry logic
    group('Phase 1: Admin Login', () => {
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
            'admin login response is JSON': (r) => loginData !== null,
            'admin login successful': (r) => loginData && loginData.success === true,
            'admin token present': (r) => loginData && loginData.token,
            'admin user marked as admin': (r) => loginData && loginData.user && loginData.user.isAdmin === true,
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

    if (!adminToken) {
        return;
    }

    // Phase 2: Email uniqueness check
    group('Phase 2: Email Uniqueness Check', () => {
        console.log(`📧 VU ${__VU}: Checking email uniqueness for ${userData1.email}`);

        const checkRes = retryRequest(() =>
            http.post(
                `${USERS_BASE_URL}/check-email`,
                JSON.stringify({ email: userData1.email }),
                {
                    headers: createAuthHeaders(null),
                    timeout: '10s'
                }
            )
        );

        checkEmailTrend.add(checkRes.timings.duration);
        const checkData = safeJsonParse(checkRes, `VU ${__VU} email check`);

        check(checkRes, {
            'email check status is 200': (r) => r.status === 200,
            'email check response is JSON': (r) => checkData !== null,
            'email is unique': (r) => checkData && checkData.isUnique === true,
        });

        sleep(0.5);
    });

    // Phase 3: User Creation with enhanced error handling
    group('Phase 3: User Creation', () => {
        // Create User 1
        console.log(`👤 VU ${__VU}: Creating user 1: ${userData1.email}`);

        const createUserPayload1 = {
            email: userData1.email,
            firstName: `TestUser1_${userData1.uniqueId.substring(0, 8)}`,
            surname: `Surname1_${__VU}_${__ITER}`,
            password: userData1.password,
            confirmPassword: userData1.password,
            dept: userData1.department,
            phoneNumber: userData1.phoneNumber,
            officeLocation: 'New York',
            companyRole: 'Software Engineer',
        };

        const createRes1 = retryRequest(() =>
            http.post(
                `${USERS_BASE_URL}/create`,
                JSON.stringify(createUserPayload1),
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '15s'
                }
            )
        );

        createUserTrend.add(createRes1.timings.duration);
        const createData1 = safeJsonParse(createRes1, `VU ${__VU} user1 creation`);

        const user1Success = check(createRes1, {
            'user1 creation status is 201': (r) => r.status === 201,
            'user1 creation successful': (r) => createData1 && createData1.success === true,
            'user1 email matches': (r) => createData1 && createData1.userEmail === userData1.email,
            'password validation passed': (r) => validatePasswordStrength(userData1.password),
            'department is valid': (r) => DEPARTMENTS.includes(userData1.department),
        });

        if (user1Success && createRes1.status === 201) {
            createdUsers.push(userData1.email);
            console.log(`✅ VU ${__VU}: User 1 created successfully`);
        } else {
            console.error(`❌ VU ${__VU}: User 1 creation failed (Status: ${createRes1.status})`);
            if (createData1) {
                console.error(`Response: ${JSON.stringify(createData1)}`);
            }
        }

        sleep(1); // Longer delay between user creations

        // Create User 2 with different data
        console.log(`👤 VU ${__VU}: Creating user 2: ${userData2.email}`);

        const createUserPayload2 = {
            email: userData2.email,
            firstName: `TestUser2_${userData2.uniqueId.substring(0, 8)}`,
            surname: `Surname2_${__VU}_${__ITER}`,
            password: userData2.password,
            confirmPassword: userData2.password,
            dept: userData2.department,
            phoneNumber: userData2.phoneNumber,
            officeLocation: 'Los Angeles',
            companyRole: 'Legal Counsel',
        };

        const createRes2 = retryRequest(() =>
            http.post(
                `${USERS_BASE_URL}/create`,
                JSON.stringify(createUserPayload2),
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '15s'
                }
            )
        );

        const createData2 = safeJsonParse(createRes2, `VU ${__VU} user2 creation`);

        const user2Success = check(createRes2, {
            'user2 creation status is 201': (r) => r.status === 201,
            'user2 creation successful': (r) => createData2 && createData2.success === true,
            'user2 has unique email': (r) => userData2.email !== userData1.email,
            'user2 has unique phone': (r) => userData2.phoneNumber !== userData1.phoneNumber,
        });

        if (user2Success && createRes2.status === 201) {
            createdUsers.push(userData2.email);
            console.log(`✅ VU ${__VU}: User 2 created successfully`);
        } else {
            console.error(`❌ VU ${__VU}: User 2 creation failed (Status: ${createRes2.status})`);
            if (createData2) {
                console.error(`Response: ${JSON.stringify(createData2)}`);
            }
        }

        sleep(1);
    });

    // Phase 4: User Management Operations (only if users were created)
    if (createdUsers.length > 0) {
        group('Phase 4: User Management', () => {
            // Get all users
            const getAllRes = retryRequest(() =>
                http.get(`${USERS_BASE_URL}`, {
                    headers: createAuthHeaders(adminToken),
                    timeout: '10s'
                })
            );

            getAllUsersTrend.add(getAllRes.timings.duration);
            const getAllData = safeJsonParse(getAllRes, `VU ${__VU} get all users`);

            check(getAllRes, {
                'get all users status is 200': (r) => r.status === 200,
                'get all users successful': (r) => getAllData && getAllData.success === true,
                'users array present': (r) => getAllData && Array.isArray(getAllData.users),
                'users array not empty': (r) => getAllData && getAllData.users && getAllData.users.length > 0,
            });

            sleep(0.5);

            // Test promotion/demotion only if we have created users
            if (createdUsers.length > 0) {
                const emailToPromote = createdUsers[0];

                // Promote user
                const promoteRes = retryRequest(() =>
                    http.put(
                        `${USERS_BASE_URL}/promote?userId=${encodeURIComponent(emailToPromote)}`,
                        null,
                        {
                            headers: createAuthHeaders(adminToken),
                            timeout: '10s'
                        }
                    )
                );

                promoteUserTrend.add(promoteRes.timings.duration);
                const promoteData = safeJsonParse(promoteRes, `VU ${__VU} promote user`);

                check(promoteRes, {
                    'promote user status is 200': (r) => r.status === 200,
                    'promote user successful': (r) => promoteData && promoteData.success === true,
                    'promote message correct': (r) => promoteData && promoteData.message === 'User promoted!',
                });

                sleep(0.5);

                // Demote user
                const demoteRes = retryRequest(() =>
                    http.put(
                        `${USERS_BASE_URL}/demote?userId=${encodeURIComponent(emailToPromote)}`,
                        null,
                        {
                            headers: createAuthHeaders(adminToken),
                            timeout: '10s'
                        }
                    )
                );

                demoteUserTrend.add(demoteRes.timings.duration);
                const demoteData = safeJsonParse(demoteRes, `VU ${__VU} demote user`);

                check(demoteRes, {
                    'demote user status is 200': (r) => r.status === 200,
                    'demote user successful': (r) => demoteData && demoteData.success === true,
                    'demote message correct': (r) => demoteData && demoteData.message === 'User demoted.',
                });

                sleep(0.5);
            }
        });
    }

    // Phase 5: Validation Testing (Fixed)
    group('Phase 5: Validation Testing', () => {
        // Test weak password rejection
        const weakPasswords = [
            'weak',              // Too short
            'password123',       // Common password
            'PASSWORD123!',      // No lowercase
            'password123!',      // No uppercase
            'Password!',         // No numbers
            'Password123',       // No special chars
            'Passwordddd123!',   // Repeated characters
        ];

        weakPasswords.forEach((weakPassword, index) => {
            const invalidUserData = generateUniqueData();
            const createPayload = {
                email: invalidUserData.email,
                firstName: `WeakPwdTest_${index}`,
                surname: 'TestSurname',
                password: weakPassword,
                confirmPassword: weakPassword,
                dept: 'LEGAL',
                phoneNumber: invalidUserData.phoneNumber,
                officeLocation: 'Test Office',
                companyRole: 'Test Role',
            };

            const createRes = http.post(
                `${USERS_BASE_URL}/create`,
                JSON.stringify(createPayload),
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '10s'
                }
            );

            check(createRes, {
                [`weak password ${index} rejected`]: (r) => r.status === 400 || r.status === 422,
            });

            if (createRes.status !== 400 && createRes.status !== 422) {
                console.error(`❌ Weak password ${index} not rejected (Status: ${createRes.status})`);
            }
        });

        sleep(0.5);

        // Test duplicate email
        if (createdUsers.length > 0) {
            const duplicateData = generateUniqueData();
            const createPayload = {
                email: createdUsers[0], // Use existing email
                firstName: 'DuplicateTest',
                surname: 'TestSurname',
                password: duplicateData.password,
                confirmPassword: duplicateData.password,
                dept: 'LEGAL',
                phoneNumber: duplicateData.phoneNumber,
                officeLocation: 'Test Office',
                companyRole: 'Test Role',
            };

            const createRes = http.post(
                `${USERS_BASE_URL}/create`,
                JSON.stringify(createPayload),
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '10s'
                }
            );

            check(createRes, {
                'duplicate email rejected': (r) => r.status === 409 || r.status === 400,
            });
        }
    });

    // Phase 6: Cleanup
    group('Phase 6: Cleanup', () => {
        createdUsers.forEach((email, index) => {
            console.log(`🗑️ VU ${__VU}: Deleting user: ${email}`);

            const deleteRes = retryRequest(() =>
                http.del(
                    `${USERS_BASE_URL}/delete?userId=${encodeURIComponent(email)}`,
                    null,
                    {
                        headers: createAuthHeaders(adminToken),
                        timeout: '10s'
                    }
                )
            );

            deleteUserTrend.add(deleteRes.timings.duration);
            const deleteData = safeJsonParse(deleteRes, `VU ${__VU} delete user`);

            check(deleteRes, {
                [`delete user ${index + 1} status is 200`]: (r) => r.status === 200,
                [`delete user ${index + 1} successful`]: (r) => deleteData && deleteData.success === true,
            });

            sleep(0.3);
        });
    });

    console.log(`🏁 VU ${__VU} Iteration ${__ITER}: Test completed`);
    sleep(0.5);
}