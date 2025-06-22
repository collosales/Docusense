import http from 'k6/http';
import { check, group, sleep } from 'static/k6';
import { Trend, Counter } from 'k6/metrics';

// Custom metrics for notification operations
const createNotificationTrend = new Trend('create_notification_duration');
const getNotificationsByUserTrend = new Trend('get_notifications_by_user_duration');
const getNotificationByIdTrend = new Trend('get_notification_by_id_duration');
const markReadTrend = new Trend('mark_notification_read_duration');
const markUnreadTrend = new Trend('mark_notification_unread_duration');
const deleteNotificationTrend = new Trend('delete_notification_duration');

// Error counters for debugging
const errorCounter = new Counter('test_errors');
const serverErrorCounter = new Counter('server_errors');
const validationErrorCounter = new Counter('validation_errors');

// Base URLs
const NOTIFICATIONS_BASE_URL = 'http://localhost:8080/api/notifications';
const USERS_BASE_URL = 'http://localhost:8080/api/users'; // For admin auth

export const options = {
    stages: [
        { duration: '5s', target: 1 },   // Start with 1 user
        { duration: '15s', target: 3 },  // Gradually increase to 3
        { duration: '20s', target: 3 },  // Hold at 3 users
        { duration: '10s', target: 5 },  // Peak at 5 users
        { duration: '10s', target: 5 },  // Hold peak
        { duration: '10s', target: 0 },  // Ramp down
    ],
    thresholds: {
        http_req_duration: ['p(95)<3000'],     // 95% of requests under 3s
        http_req_failed: ['rate<0.30'],        // Less than 30% failure rate
        test_errors: ['count<15'],             // Max 15 test errors
        server_errors: ['count<5'],            // Max 5 server errors
        validation_errors: ['count<10'],       // Max 10 validation errors
    },
};

// Notification types and priorities for realistic testing
const NOTIFICATION_TYPES = [
    'DOCUMENT_SHARED',
    'DOCUMENT_UPDATED',
    'COMMENT_ADDED',
    'REVIEW_REQUESTED',
    'DEADLINE_REMINDER',
    'SYSTEM_MAINTENANCE',
    'SECURITY_ALERT'
];

const NOTIFICATION_PRIORITIES = ['LOW', 'MEDIUM', 'HIGH', 'URGENT'];

// Helper function to generate unique test data
function generateUniqueData() {
    const timestamp = Date.now();
    const randomSuffix = Math.random().toString(36).substring(2, 8);
    const vuIteration = `${__VU}_${__ITER}`;
    const uniqueId = `${timestamp}_${vuIteration}_${randomSuffix}`;

    return {
        uniqueId: uniqueId,
        userId: Math.floor(Math.random() * 1000) + 1, // Random user ID between 1-1000
        recipientEmail: `user_${uniqueId}@testdomain.com`,
        notificationType: NOTIFICATION_TYPES[Math.floor(Math.random() * NOTIFICATION_TYPES.length)],
        priority: NOTIFICATION_PRIORITIES[Math.floor(Math.random() * NOTIFICATION_PRIORITIES.length)]
    };
}

// Enhanced headers with better error handling
function createAuthHeaders(token, contentType = 'application/json') {
    const headers = {
        'Content-Type': contentType,
        'Accept': 'application/json',
        'User-Agent': 'k6-notification-test/1.0'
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

        // Check for empty response but allow it for some endpoints
        if (response.body.trim() === '' && response.status !== 200) {
            console.error(`❌ ${context}: Empty response body (Status: ${response.status})`);
            errorCounter.add(1);
            return null;
        }

        // Handle string responses (like success messages)
        if (response.body.trim() !== '' && !response.body.trim().startsWith('{') && !response.body.trim().startsWith('[')) {
            return { message: response.body.trim() };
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

// Generate realistic notification message
function generateNotificationMessage(type, recipientName = 'User') {
    const messages = {
        'DOCUMENT_SHARED': `Document "Project Report Q4" has been shared with you by John Doe`,
        'DOCUMENT_UPDATED': `Document "Budget Analysis" has been updated by Jane Smith`,
        'COMMENT_ADDED': `New comment added to document "Meeting Notes" by Mike Johnson`,
        'REVIEW_REQUESTED': `Review requested for document "Policy Changes" - deadline in 2 days`,
        'DEADLINE_REMINDER': `Reminder: Document review deadline approaching in 24 hours`,
        'SYSTEM_MAINTENANCE': `Scheduled system maintenance will begin at 2:00 AM UTC`,
        'SECURITY_ALERT': `Unusual login activity detected on your account`
    };

    return messages[type] || `${type} notification for ${recipientName}`;
}

// Admin authentication function
function authenticateAdmin() {
    const adminEmail = 'admin@docusense.com';
    const adminPassword = 'b';

    const loginPayload = `email=${encodeURIComponent(adminEmail)}&password=${encodeURIComponent(adminPassword)}`;

    const loginRes = retryRequest(() =>
        http.post(`${USERS_BASE_URL}/login`, loginPayload, {
            headers: createAuthHeaders(null, 'application/x-www-form-urlencoded'),
            timeout: '30s'
        })
    );

    const loginData = safeJsonParse(loginRes, 'Admin login');

    if (loginRes.status === 200 && loginData && loginData.token) {
        return loginData.token;
    }

    console.error(`❌ Admin authentication failed (Status: ${loginRes.status})`);
    return null;
}

export default function () {
    let adminToken = '';
    let createdNotificationIds = [];
    let testUserId = null;

    // Generate unique test data for this iteration
    const testData1 = generateUniqueData();
    const testData2 = generateUniqueData();
    const testData3 = generateUniqueData();

    // Use consistent user ID for user-based operations
    testUserId = testData1.userId;

    console.log(`🆔 VU ${__VU} Iteration ${__ITER}: Starting notification tests`);

    // Phase 1: Admin Authentication
    group('Phase 1: Authentication', () => {
        console.log(`🔑 VU ${__VU}: Admin authentication`);

        adminToken = authenticateAdmin();

        if (!adminToken) {
            console.error(`❌ VU ${__VU}: Authentication failed - aborting test`);
            errorCounter.add(1);
            return;
        }

        console.log(`✅ VU ${__VU}: Admin authenticated successfully`);
        sleep(0.3);
    });

    if (!adminToken) {
        return;
    }

    // Phase 2: Create Notifications
    group('Phase 2: Create Notifications', () => {
        // Create notification 1
        console.log(`📢 VU ${__VU}: Creating notification 1`);

        const notification1 = {
            recipient: testData1.recipientEmail,
            message: generateNotificationMessage(testData1.notificationType),
            type: testData1.notificationType,
            priority: testData1.priority,
            userId: testUserId,
            isRead: false,
            createdAt: new Date().toISOString()
        };

        const createRes1 = retryRequest(() =>
            http.post(
                `${NOTIFICATIONS_BASE_URL}/create`,
                JSON.stringify(notification1),
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '15s'
                }
            )
        );

        createNotificationTrend.add(createRes1.timings.duration);
        const createData1 = safeJsonParse(createRes1, `VU ${__VU} notification1 creation`);

        const notification1Success = check(createRes1, {
            'notification1 creation status is 201': (r) => r.status === 201,
            'notification1 creation successful': (r) => createData1 && (createData1.id || createData1.notificationId),
            'notification1 recipient matches': (r) => createData1 && createData1.recipient === testData1.recipientEmail,
            'notification1 message not empty': (r) => createData1 && createData1.message && createData1.message.length > 0,
        });

        if (notification1Success && createRes1.status === 201 && createData1) {
            const notificationId = createData1.id || createData1.notificationId;
            if (notificationId) {
                createdNotificationIds.push(notificationId);
                console.log(`✅ VU ${__VU}: Notification 1 created successfully (ID: ${notificationId})`);
            }
        } else {
            console.error(`❌ VU ${__VU}: Notification 1 creation failed (Status: ${createRes1.status})`);
            if (createData1) {
                console.error(`Response: ${JSON.stringify(createData1)}`);
            }
        }

        sleep(0.5);

        // Create notification 2
        console.log(`📢 VU ${__VU}: Creating notification 2`);

        const notification2 = {
            recipient: testData2.recipientEmail,
            message: generateNotificationMessage(testData2.notificationType),
            type: testData2.notificationType,
            priority: testData2.priority,
            userId: testUserId,
            isRead: false,
            createdAt: new Date().toISOString()
        };

        const createRes2 = retryRequest(() =>
            http.post(
                `${NOTIFICATIONS_BASE_URL}/create`,
                JSON.stringify(notification2),
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '15s'
                }
            )
        );

        const createData2 = safeJsonParse(createRes2, `VU ${__VU} notification2 creation`);

        const notification2Success = check(createRes2, {
            'notification2 creation status is 201': (r) => r.status === 201,
            'notification2 creation successful': (r) => createData2 && (createData2.id || createData2.notificationId),
            'notification2 has different recipient': (r) => testData2.recipientEmail !== testData1.recipientEmail,
        });

        if (notification2Success && createRes2.status === 201 && createData2) {
            const notificationId = createData2.id || createData2.notificationId;
            if (notificationId) {
                createdNotificationIds.push(notificationId);
                console.log(`✅ VU ${__VU}: Notification 2 created successfully (ID: ${notificationId})`);
            }
        }

        sleep(0.5);

        // Create notification 3 for the same user to test user-based retrieval
        console.log(`📢 VU ${__VU}: Creating notification 3 for user ${testUserId}`);

        const notification3 = {
            recipient: `user${testUserId}@company.com`,
            message: generateNotificationMessage(testData3.notificationType),
            type: testData3.notificationType,
            priority: testData3.priority,
            userId: testUserId,
            isRead: false,
            createdAt: new Date().toISOString()
        };

        const createRes3 = retryRequest(() =>
            http.post(
                `${NOTIFICATIONS_BASE_URL}/create`,
                JSON.stringify(notification3),
                {
                    headers: createAuthHeaders(adminToken),
                    timeout: '15s'
                }
            )
        );

        const createData3 = safeJsonParse(createRes3, `VU ${__VU} notification3 creation`);

        if (createRes3.status === 201 && createData3) {
            const notificationId = createData3.id || createData3.notificationId;
            if (notificationId) {
                createdNotificationIds.push(notificationId);
                console.log(`✅ VU ${__VU}: Notification 3 created successfully (ID: ${notificationId})`);
            }
        }

        sleep(0.5);
    });

    // Phase 3: Read Operations
    group('Phase 3: Read Operations', () => {
        // Get notifications by user ID
        console.log(`📋 VU ${__VU}: Getting notifications for user ${testUserId}`);

        const getUserNotificationsRes = retryRequest(() =>
            http.get(`${NOTIFICATIONS_BASE_URL}/user/${testUserId}`, {
                headers: createAuthHeaders(adminToken),
                timeout: '10s'
            })
        );

        getNotificationsByUserTrend.add(getUserNotificationsRes.timings.duration);
        const getUserNotificationsData = safeJsonParse(getUserNotificationsRes, `VU ${__VU} get user notifications`);

        check(getUserNotificationsRes, {
            'get user notifications status is 200 or 404': (r) => r.status === 200 || r.status === 404,
            'get user notifications response is valid': (r) => {
                if (r.status === 200) {
                    return getUserNotificationsData && Array.isArray(getUserNotificationsData);
                } else if (r.status === 404) {
                    return getUserNotificationsData && getUserNotificationsData.message;
                }
                return false;
            },
        });

        sleep(0.5);

        // Get individual notifications by ID
        if (createdNotificationIds.length > 0) {
            const notificationId = createdNotificationIds[0];
            console.log(`📄 VU ${__VU}: Getting notification by ID: ${notificationId}`);

            const getNotificationRes = retryRequest(() =>
                http.get(`${NOTIFICATIONS_BASE_URL}/${notificationId}`, {
                    headers: createAuthHeaders(adminToken),
                    timeout: '10s'
                })
            );

            getNotificationByIdTrend.add(getNotificationRes.timings.duration);
            const getNotificationData = safeJsonParse(getNotificationRes, `VU ${__VU} get notification by ID`);

            check(getNotificationRes, {
                'get notification by ID status is 200': (r) => r.status === 200,
                'get notification by ID successful': (r) => getNotificationData && (getNotificationData.id || getNotificationData.notificationId),
                'notification has required fields': (r) => getNotificationData && getNotificationData.message && getNotificationData.recipient,
            });

            sleep(0.5);
        }
    });

    // Phase 4: Update Operations (Mark Read/Unread)
    group('Phase 4: Update Operations', () => {
        if (createdNotificationIds.length > 0) {
            const notificationId = createdNotificationIds[0];

            // Mark as read
            console.log(`✅ VU ${__VU}: Marking notification ${notificationId} as read`);

            const markReadRes = retryRequest(() =>
                http.put(
                    `${NOTIFICATIONS_BASE_URL}/${notificationId}/mark-read`,
                    null,
                    {
                        headers: createAuthHeaders(adminToken),
                        timeout: '10s'
                    }
                )
            );

            markReadTrend.add(markReadRes.timings.duration);
            const markReadData = safeJsonParse(markReadRes, `VU ${__VU} mark as read`);

            check(markReadRes, {
                'mark as read status is 200': (r) => r.status === 200,
                'mark as read successful': (r) => {
                    return markReadData &&
                        (markReadData.message === 'Notification marked as read.' ||
                            markReadRes.body.includes('marked as read'));
                },
            });

            sleep(0.5);

            // Mark as unread
            console.log(`❌ VU ${__VU}: Marking notification ${notificationId} as unread`);

            const markUnreadRes = retryRequest(() =>
                http.put(
                    `${NOTIFICATIONS_BASE_URL}/${notificationId}/mark-unread`,
                    null,
                    {
                        headers: createAuthHeaders(adminToken),
                        timeout: '10s'
                    }
                )
            );

            markUnreadTrend.add(markUnreadRes.timings.duration);
            const markUnreadData = safeJsonParse(markUnreadRes, `VU ${__VU} mark as unread`);

            check(markUnreadRes, {
                'mark as unread status is 200': (r) => r.status === 200,
                'mark as unread successful': (r) => {
                    return markUnreadData &&
                        (markUnreadData.message === 'Notification marked as unread.' ||
                            markUnreadRes.body.includes('marked as unread'));
                },
            });

            sleep(0.5);
        }
    });

    // Phase 5: Validation Testing
    group('Phase 5: Validation Testing', () => {
        // Test missing recipient
        console.log(`🚫 VU ${__VU}: Testing validation - missing recipient`);

        const invalidNotification1 = {
            message: "Test message without recipient",
            type: "TEST",
            priority: "LOW"
        };

        const invalidRes1 = http.post(
            `${NOTIFICATIONS_BASE_URL}/create`,
            JSON.stringify(invalidNotification1),
            {
                headers: createAuthHeaders(adminToken),
                timeout: '10s'
            }
        );

        check(invalidRes1, {
            'missing recipient rejected': (r) => r.status === 400,
        });

        if (invalidRes1.status !== 400) {
            console.error(`❌ Missing recipient not rejected (Status: ${invalidRes1.status})`);
            validationErrorCounter.add(1);
        }

        sleep(0.3);

        // Test empty message
        console.log(`🚫 VU ${__VU}: Testing validation - empty message`);

        const invalidNotification2 = {
            recipient: "test@example.com",
            message: "",
            type: "TEST",
            priority: "LOW"
        };

        const invalidRes2 = http.post(
            `${NOTIFICATIONS_BASE_URL}/create`,
            JSON.stringify(invalidNotification2),
            {
                headers: createAuthHeaders(adminToken),
                timeout: '10s'
            }
        );

        check(invalidRes2, {
            'empty message rejected': (r) => r.status === 400,
        });

        if (invalidRes2.status !== 400) {
            console.error(`❌ Empty message not rejected (Status: ${invalidRes2.status})`);
            validationErrorCounter.add(1);
        }

        sleep(0.3);

        // Test non-existent notification operations
        const nonExistentId = 999999;

        // Try to get non-existent notification
        const getNonExistentRes = http.get(`${NOTIFICATIONS_BASE_URL}/${nonExistentId}`, {
            headers: createAuthHeaders(adminToken),
            timeout: '10s'
        });

        check(getNonExistentRes, {
            'non-existent notification returns 404': (r) => r.status === 404,
        });

        // Try to mark non-existent notification as read
        const markNonExistentRes = http.put(
            `${NOTIFICATIONS_BASE_URL}/${nonExistentId}/mark-read`,
            null,
            {
                headers: createAuthHeaders(adminToken),
                timeout: '10s'
            }
        );

        check(markNonExistentRes, {
            'mark non-existent as read returns 404': (r) => r.status === 404,
        });

        sleep(0.3);
    });

    // Phase 6: Cleanup
    group('Phase 6: Cleanup', () => {
        createdNotificationIds.forEach((notificationId, index) => {
            console.log(`🗑️ VU ${__VU}: Deleting notification: ${notificationId}`);

            const deleteRes = retryRequest(() =>
                http.del(
                    `${NOTIFICATIONS_BASE_URL}/${notificationId}`,
                    null,
                    {
                        headers: createAuthHeaders(adminToken),
                        timeout: '10s'
                    }
                )
            );

            deleteNotificationTrend.add(deleteRes.timings.duration);
            const deleteData = safeJsonParse(deleteRes, `VU ${__VU} delete notification`);

            check(deleteRes, {
                [`delete notification ${index + 1} status is 200`]: (r) => r.status === 200,
                [`delete notification ${index + 1} successful`]: (r) => {
                    return deleteData &&
                        (deleteData.message === 'Notification deleted.' ||
                            deleteRes.body.includes('deleted'));
                },
            });

            sleep(0.2);
        });
    });

    console.log(`🏁 VU ${__VU} Iteration ${__ITER}: Notification tests completed`);
    sleep(0.5);
}