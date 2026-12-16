import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE, SKU, passwordToken } from './config.js';

export const options = {
	scenarios: {
		checkout: {
			executor: 'constant-arrival-rate',
			rate: 2,
			timeUnit: '1s',
			duration: '20s',
			preAllocatedVUs: 5,
		},
	},
	thresholds: {
		http_req_duration: ['p(95)<2000'],
	},
};

export function setup() {
	return { token: passwordToken('alice', 'alice') };
}

export default function (data) {
	const headers = {
		Authorization: `Bearer ${data.token}`,
		'Content-Type': 'application/json',
		'Idempotency-Key': `${__VU}-${__ITER}-${Date.now()}`,
	};
	const cart = http.post(
		`${BASE}/api/1.0/cart/items`,
		JSON.stringify({ sku: SKU, quantity: 1 }),
		{ headers }
	);
	check(cart, { 'cart accepted': (r) => r.status === 200 || r.status === 409 });

	const order = http.post(`${BASE}/api/1.0/orders`, null, { headers });
	check(order, {
		'order created or rejected': (r) => r.status === 201 || r.status === 409 || r.status === 400,
	});
	sleep(0.5);
}
