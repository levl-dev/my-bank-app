package contracts.accounts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
	description("deposit account")
	request {
		method POST()
		url '/internal/accounts/user1/deposit'
		headers {
			header('Authorization', 'Bearer test-token')
			contentType(applicationJson())
		}
		body([
				amount: 100.00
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
				balance  : 200.00,
				version  : 0
		])
	}
}
