import http from 'k6/http';

export const BASE = __ENV.BASE_URL || 'http://localhost:8080';
export const KEYCLOAK = __ENV.KEYCLOAK_URL || 'http://localhost:8180';
export const SKU = __ENV.SKU || 'MUG-RED';

export function passwordToken(username, password) {
	const response = http.post(
		`${KEYCLOAK}/realms/marketplace/protocol/openid-connect/token`,
		{
			grant_type: 'password',
			client_id: 'storefront',
			username,
			password,
		}
	);
	if (response.status !== 200) {
		throw new Error(`token ${username} failed: ${response.status} ${response.body}`);
	}
	return response.json('access_token');
}

export function serviceToken() {
	const response = http.post(
		`${KEYCLOAK}/realms/marketplace/protocol/openid-connect/token`,
		{
			grant_type: 'client_credentials',
			client_id: 'order-service',
			client_secret: 'order-service-secret',
		}
	);
	if (response.status !== 200) {
		throw new Error(`service token failed: ${response.status} ${response.body}`);
	}
	return response.json('access_token');
}
