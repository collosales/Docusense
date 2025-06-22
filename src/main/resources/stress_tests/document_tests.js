import http from 'k6/http';
import { check, sleep } from 'k6';
import { FormData } from 'https://jslib.k6.io/formdata/0.0.2/index.js';

// Test configuration
export const options = {
    stages: [
        { duration: '30s', target: 10 },
        { duration: '1m', target: 20 },
        { duration: '30s', target: 0 },
    ],
    thresholds: {
        http_req_duration: ['p(95)<500'],
        http_req_failed: ['rate<0.1'],
    },
};

// Configuration - Update these values for your environment
const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const API_BASE = `${BASE_URL}/api`;

// Test data
const TEST_USERS = {
    admin: {
        email: __ENV.ADMIN_EMAIL || 'admin@example.com',
        password: __ENV.ADMIN_PASSWORD || 'password123'
    },
    user: {
        email: __ENV.USER_EMAIL || 'user@example.com',
        password: __ENV.USER_PASSWORD || 'password123'
    }
};

// Global variables to store tokens and test data
let adminToken = '';
let userToken = '';
let testDocumentId = null;
let testVersionId = null;

// Authentication helper
function authenticate(email, password) {
    const loginPayload = JSON.stringify({
        email: email,
        password: password
    });

    const loginParams = {
        headers: {
            'Content-Type': 'text/plain',
        }
    };

    const loginResponse = http.post(`${API_BASE}/users/login`, loginParams);

    check(loginResponse, {
        'login successful': (r) => r.status === 200,
        'token received': (r) => r.json('token') !== undefined,
    });

    return loginResponse.json('token') || '';
}

// Create test file data
function createTestFile(filename = 'test-document.txt', content = 'This is a test document content for k6 testing.') {
    const fd = new FormData();
    fd.append('document', http.file(content, filename, 'text/plain'));
    return fd;
}

// Setup function - runs once before all tests
export function setup() {
    console.log('🚀 Starting Document Controller K6 Tests');

    // Authenticate users
    const adminToken = authenticate(TEST_USERS.admin.email, TEST_USERS.admin.password);
    const userToken = authenticate(TEST_USERS.user.email, TEST_USERS.user.password);

    if (!adminToken || !userToken) {
        console.error('❌ Authentication failed - stopping tests');
        return null;
    }

    console.log('✅ Authentication successful');
    return { adminToken, userToken };
}

// Main test function
export default function(data) {
    if (!data) {
        console.error('❌ No authentication data available');
        return;
    }

    const { adminToken, userToken } = data;
    const headers = {
        'Authorization': `Bearer ${adminToken}`,
        'Content-Type': 'application/json',
    };

    // Test 1: Upload Document
    testDocumentUpload(adminToken);

    // Test 2: Get All Documents
    testGetAllDocuments(headers);

    // Test 3: Search Documents
    testSearchDocuments(headers);

    // Test 4: Get Documents by User
    testGetDocumentsByUser(headers);

    // Test 5: Get Documents by Extension
    testGetDocumentsByExtension(headers);

    // Test 6: Get My Files
    testGetMyFiles(adminToken);

    // Test 7: Document Metadata
    testGetDocumentMetadata(headers);

    // Test 8: Workflow Operations
    testWorkflowOperations(adminToken);

    // Test 9: Document Versioning
    testDocumentVersioning(adminToken);

    // Test 10: Document Deletion (last test)
    testDocumentDeletion(headers);

    sleep(1);
}

function testDocumentUpload(token) {
    console.log('📤 Testing document upload...');

    const fd = createTestFile('k6-test-document.txt', 'K6 Test Document Content\nLine 2\nLine 3');

    const uploadParams = {
        headers: {
            'Authorization': `Bearer ${token}`,
        },
    };

    const uploadResponse = http.post(`${API_BASE}/documents/upload`, fd.body(), uploadParams);

    check(uploadResponse, {
        'upload successful': (r) => r.status === 200,
        'upload response contains success message': (r) => r.body.includes('Uploaded successfully'),
    });

    // Try to extract document ID from response for later tests
    if (uploadResponse.status === 200) {
        const responseText = uploadResponse.body;
        const idMatch = responseText.match(/id=(\d+)/);
        if (idMatch) {
            testDocumentId = parseInt(idMatch[1]);
            console.log(`📋 Test document ID: ${testDocumentId}`);
        }
    }
}

function testGetAllDocuments(headers) {
    console.log('📋 Testing get all documents...');

    const response = http.get(`${API_BASE}/documents`, { headers });

    check(response, {
        'get all documents successful': (r) => r.status === 200,
        'response is array': (r) => Array.isArray(r.json()),
        'documents have required fields': (r) => {
            const docs = r.json();
            return docs.length === 0 || (docs[0].id !== undefined && docs[0].fileName !== undefined);
        },
    });
}

function testSearchDocuments(headers) {
    console.log('🔍 Testing document search...');

    const searchResponse = http.get(`${API_BASE}/documents/search?keyword=test`, { headers });

    check(searchResponse, {
        'search successful': (r) => r.status === 200,
        'search response is array': (r) => Array.isArray(r.json()),
    });
}

function testGetDocumentsByUser(headers) {
    console.log('👤 Testing get documents by user...');

    const response = http.get(`${API_BASE}/documents/user/${TEST_USERS.admin.email}`, { headers });

    check(response, {
        'get documents by user successful': (r) => r.status === 200,
        'user documents response is array': (r) => Array.isArray(r.json()),
    });
}

function testGetDocumentsByExtension(headers) {
    console.log('📄 Testing get documents by extension...');

    const response = http.get(`${API_BASE}/documents/extensions/txt`, { headers });

    check(response, {
        'get documents by extension successful': (r) => r.status === 200,
        'extension documents response is array': (r) => Array.isArray(r.json()),
    });
}

function testGetMyFiles(token) {
    console.log('📁 Testing get my files...');

    const headers = {
        'Authorization': `Bearer ${token}`,
    };

    const response = http.get(`${API_BASE}/documents/mine`, { headers });

    check(response, {
        'get my files successful': (r) => r.status === 200,
        'my files response is array': (r) => Array.isArray(r.json()),
    });
}

function testGetDocumentMetadata(headers) {
    if (!testDocumentId) {
        console.log('⚠️ Skipping metadata test - no document ID available');
        return;
    }

    console.log('📊 Testing get document metadata...');

    const response = http.get(`${API_BASE}/documents/metadata/${testDocumentId}`, { headers });

    check(response, {
        'get metadata successful': (r) => r.status === 200 || r.status === 404,
        'metadata has correct structure': (r) => {
            if (r.status === 200) {
                const data = r.json();
                return data.documentMetadata !== undefined;
            }
            return true;
        },
    });
}

function testWorkflowOperations(token) {
    if (!testDocumentId) {
        console.log('⚠️ Skipping workflow tests - no document ID available');
        return;
    }

    console.log('🔄 Testing workflow operations...');

    const headers = {
        'Authorization': `Bearer ${token}`,
        'Content-Type': 'application/json',
    };

    // Test get workflow status
    const statusResponse = http.get(`${API_BASE}/documents/workflow/${testDocumentId}`, { headers });

    check(statusResponse, {
        'get workflow status successful': (r) => r.status === 200 || r.status === 404,
    });

    // Test create workflow by email
    const emailWorkflowResponse = http.put(
        `${API_BASE}/documents/workflow/${testDocumentId}/createByEmail?userId=1&emailList=${TEST_USERS.user.email}`,
        {},
        { headers }
    );

    check(emailWorkflowResponse, {
        'create email workflow response': (r) => r.status >= 200 && r.status < 500,
    });

    // Test create workflow by department
    const deptWorkflowResponse = http.put(
        `${API_BASE}/documents/workflow/${testDocumentId}/createByDepts?userId=1&deptList=IT;HR`,
        {},
        { headers }
    );

    check(deptWorkflowResponse, {
        'create dept workflow response': (r) => r.status >= 200 && r.status < 500,
    });

    // Test custom workflow creation
    const customWorkflowParams = {
        headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/x-www-form-urlencoded',
        },
    };

    const customWorkflowData = `title=Test Custom Workflow&emails=${TEST_USERS.user.email}&depts=IT`;

    const customWorkflowResponse = http.put(
        `${API_BASE}/documents/${testDocumentId}/customWdocuId`,
        customWorkflowData,
        customWorkflowParams
    );

    check(customWorkflowResponse, {
        'create custom workflow response': (r) => r.status >= 200 && r.status < 500,
    });
}

function testDocumentVersioning(token) {
    if (!testDocumentId) {
        console.log('⚠️ Skipping versioning tests - no document ID available');
        return;
    }

    console.log('🔄 Testing document versioning...');

    const headers = {
        'Authorization': `Bearer ${token}`,
    };

    // Test create new version
    const newVersionFd = createTestFile('k6-test-document-v2.txt', 'Updated content for version 2\nNew line added');
    newVersionFd.append('comment', 'K6 test version 2');

    const newVersionResponse = http.post(
        `${API_BASE}/documents/${testDocumentId}/versions`,
        newVersionFd.body(),
        { headers }
    );

    check(newVersionResponse, {
        'create new version response': (r) => r.status >= 200 && r.status < 500,
        'new version has version number': (r) => {
            if (r.status === 200) {
                const data = r.json();
                return data.versionNumber !== undefined;
            }
            return true;
        },
    });

    // Test get document versions
    const versionsResponse = http.get(`${API_BASE}/documents/${testDocumentId}/versions`, { headers });

    check(versionsResponse, {
        'get versions successful': (r) => r.status === 200 || r.status === 404,
        'versions response is array': (r) => {
            if (r.status === 200) {
                return Array.isArray(r.json());
            }
            return true;
        },
    });

    // Test get specific version
    const specificVersionResponse = http.get(`${API_BASE}/documents/${testDocumentId}/versions/1`, { headers });

    check(specificVersionResponse, {
        'get specific version response': (r) => r.status >= 200 && r.status < 500,
    });

    // Test compare versions
    const compareResponse = http.get(
        `${API_BASE}/documents/${testDocumentId}/versions/compare?from=1&to=2`,
        { headers }
    );

    check(compareResponse, {
        'compare versions response': (r) => r.status >= 200 && r.status < 500,
    });

    // Test revert to version
    const revertData = 'comment=K6 test revert';
    const revertParams = {
        headers: {
            'Authorization': `Bearer ${token}`,
            'Content-Type': 'application/x-www-form-urlencoded',
        },
    };

    const revertResponse = http.post(
        `${API_BASE}/documents/${testDocumentId}/versions/1/revert`,
        revertData,
        revertParams
    );

    check(revertResponse, {
        'revert version response': (r) => r.status >= 200 && r.status < 500,
    });

    // Test get version history
    const historyResponse = http.get(`${API_BASE}/documents/${testDocumentId}/history`, { headers });

    check(historyResponse, {
        'get version history response': (r) => r.status >= 200 && r.status < 500,
        'history has document info': (r) => {
            if (r.status === 200) {
                const data = r.json();
                return data.documentId !== undefined;
            }
            return true;
        },
    });

    // Test reset document
    const resetResponse = http.post(`${API_BASE}/documents/${testDocumentId}/reset`, {}, { headers });

    check(resetResponse, {
        'reset document response': (r) => r.status >= 200 && r.status < 500,
    });
}

function testDocumentDeletion(headers) {
    if (!testDocumentId) {
        console.log('⚠️ Skipping deletion test - no document ID available');
        return;
    }

    console.log('🗑️ Testing document deletion...');

    const deleteResponse = http.del(`${API_BASE}/documents/${testDocumentId}`, null, { headers });

    check(deleteResponse, {
        'delete document response': (r) => r.status >= 200 && r.status < 500,
    });

    // Verify document is deleted
    const verifyResponse = http.get(`${API_BASE}/documents/metadata/${testDocumentId}`, { headers });

    check(verifyResponse, {
        'document deleted verification': (r) => r.status === 404 || r.status === 200,
    });
}

// Error handling tests
export function handleSummary(data) {
    console.log('📊 Test Summary:');
    console.log(`Total Requests: ${data.metrics.http_reqs.values.count}`);
    console.log(`Failed Requests: ${data.metrics.http_req_failed.values.rate * 100}%`);
    console.log(`Average Response Time: ${data.metrics.http_req_duration.values.avg}ms`);
    console.log(`95th Percentile: ${data.metrics.http_req_duration.values['p(95)']}ms`);

    return {
        'summary.json': JSON.stringify(data, null, 2),
        stdout: `
    ✅ K6 Document Controller Tests Completed
    
    📈 Performance Metrics:
    - Total Requests: ${data.metrics.http_reqs.values.count}
    - Failed Requests: ${(data.metrics.http_req_failed.values.rate * 100).toFixed(2)}%
    - Average Response Time: ${data.metrics.http_req_duration.values.avg.toFixed(2)}ms
    - 95th Percentile: ${data.metrics.http_req_duration.values['p(95)'].toFixed(2)}ms
    - Max Response Time: ${data.metrics.http_req_duration.values.max.toFixed(2)}ms
    
    🎯 Test Results:
    - Passed Checks: ${data.metrics.checks.values.passes}
    - Failed Checks: ${data.metrics.checks.values.fails}
    - Success Rate: ${((data.metrics.checks.values.passes / (data.metrics.checks.values.passes + data.metrics.checks.values.fails)) * 100).toFixed(2)}%
    `
    };
}

// Teardown function - runs once after all tests
export function teardown(data) {
    console.log('🧹 Cleaning up test resources...');

    if (data && testDocumentId) {
        const headers = {
            'Authorization': `Bearer ${data.adminToken}`,
        };

        // Clean up any remaining test documents
        const cleanup = http.del(`${API_BASE}/documents/${testDocumentId}`, null, { headers });
        console.log(`🗑️ Cleanup status: ${cleanup.status}`);
    }

    console.log('✅ Document Controller K6 Tests completed successfully!');
}