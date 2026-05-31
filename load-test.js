import http from 'k6/http';
import { check, sleep } from 'k6';

export const options = {
    vus: 250,
    duration: '1m',
};

export default function () {

    const payload = JSON.stringify({
        transactionId: 'TXN-' + __VU + '-' + __ITER,
        senderId: 1,
        receiverId: 2,
        amount: 500,
        currency: 'INR'
    });

    const params = {
        headers: {
            'Content-Type': 'application/json',
        },
    };

    const response = http.post(
        'http://localhost:8080/v1/payments',
        payload,
        params
    );

    check(response, {
        'status is 202': (r) => r.status === 202,
    });

    sleep(1);
}