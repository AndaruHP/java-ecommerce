import http from 'k6/http';
import { check } from 'k6';
import { Counter } from 'k6/metrics';
import { BASE, SKU, passwordToken, serviceToken } from './config.js';

const reserved = new Counter('flash_reserved');
const rejected = new Counter('flash_rejected');

export const options = {
	scenarios: {
		flash: {
			executor: 'shared-iterations',
			vus: 20,
			iterations: 20,
			maxDuration: '30s',
		},
	},
};

export function setup() {
	const seller = passwordToken('bob', 'bob');
	const seed = http.put(
		`${BASE}/api/1.0/stock/${SKU}`,
		JSON.stringify({ available: 5 }),
		{
			headers: {
				Authorization: `Bearer ${seller}`,
				'Content-Type': 'application/json',
			},
		}
	);
	if (seed.status !== 200) {
		throw new Error(`seed stock failed: ${seed.status} ${seed.body}`);
	}
	return { service: serviceToken() };
}

export default function (data) {
	const response = http.post(
		`${BASE}/api/1.0/stock/${SKU}/reserve`,
		JSON.stringify({ quantity: 1 }),
		{
			headers: {
				Authorization: `Bearer ${data.service}`,
				'Content-Type': 'application/json',
			},
		}
	);
	check(response, {
		'reserved or conflict': (r) => r.status === 200 || r.status === 409,
	});
	if (response.status === 200) {
		reserved.add(1);
	} else if (response.status === 409) {
		rejected.add(1);
	}
}
