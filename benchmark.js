import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    stages: [
        { duration: '30s', target: 50 },
        { duration: '1m', target: 50 },
        { duration: '2m', target: 300 },
        { duration: '2m', target: 1000 },
        { duration: '2m', target: 2000 },
        { duration: '30s', target: 0 },
    ],
    thresholds: {
        http_req_duration: ['p(95)<500', 'p(99)<1000'],
        http_req_failed: ['rate<0.05'],
    },
};

export default function () {
    const baseUrl = __ENV.BASE_URL || 'http://localhost:8080';
    const res = http.get(`${baseUrl}/api/assets`, {
        headers: {
            'Content-Type': 'application/json',
        },
    });

    check(res, {
        'status 200': (response) => response.status === 200,
        'body is array': (response) => Array.isArray(JSON.parse(response.body)),
    });

    sleep(1);
}
