import http from 'k6/http';
import { check, sleep } from 'k6';
import { BASE, SKU } from './config.js';

export const options = {
	scenarios: {
		browse: {
			executor: 'constant-vus',
			vus: 5,
			duration: '30s',
		},
	},
	thresholds: {
		http_req_failed: ['rate<0.05'],
		http_req_duration: ['p(95)<800'],
	},
};

export default function () {
	const list = http.get(`${BASE}/api/1.0/products?page=0&size=20`);
	check(list, { 'list 200': (r) => r.status === 200 });

	const search = http.get(`${BASE}/api/1.0/search?q=mug`);
	check(search, { 'search 200': (r) => r.status === 200 });

	const trending = http.get(`${BASE}/api/1.0/recommendations/trending`);
	check(trending, { 'trending 200': (r) => r.status === 200 });

	const sku = http.get(`${BASE}/api/1.0/products/sku/${SKU}`);
	check(sku, { 'sku 200 or 404': (r) => r.status === 200 || r.status === 404 });

	sleep(1);
}
