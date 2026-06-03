package contracts.accounts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
	description("withdraw account")
	request {
		method POST()
		url '/internal/accounts/user1/withdraw'
		headers {
			header('Authorization', 'Bearer test-token')
			contentType(applicationJson())
		}
		body([
				amount: 50.00
		])
	}
	response {
		status 200
		headers {
			contentType(applicationJson())
		}
		body([
				id       : 1,
				login    : 'user1',
				fullName : 'User One',
				birthDate: '1990-01-01',
				balance  : 150.00,
				version  : 0
		])
	}
}
