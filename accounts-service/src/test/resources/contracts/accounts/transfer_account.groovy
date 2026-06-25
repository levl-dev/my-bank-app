package contracts.accounts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
	description("transfer between accounts")
	request {
		method POST()
		url '/internal/accounts/transfer'
		headers {
			header('Authorization', 'Bearer test-token')
			contentType(applicationJson())
		}
		body([
				fromLogin: 'user1',
				toLogin  : 'user2',
				amount   : 50.00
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
				balance  : 50.00,
				version  : 0
		])
	}
}
