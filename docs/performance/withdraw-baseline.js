import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
  vus: Number(__ENV.VUS || 50),
  iterations: Number(__ENV.ITERATIONS || 1000),
  thresholds: {
    http_req_failed: ['rate<0.05'],
    http_req_duration: ['p(95)<1000'],
  },
};

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const ACCESS_TOKEN = __ENV.ACCESS_TOKEN;
const ACCOUNT_ID = __ENV.ACCOUNT_ID;
const AMOUNT = Number(__ENV.AMOUNT || 1000);

export default function () {
  const response = http.post(
    `${BASE_URL}/api/v1/accounts/${ACCOUNT_ID}/withdraw`,
    JSON.stringify({ amount: AMOUNT }),
    {
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${ACCESS_TOKEN}`,
      },
    },
  );

  check(response, {
    'withdraw succeeded or rejected by balance': (res) => res.status === 201 || res.status === 400,
  });

  sleep(0.1);
}
