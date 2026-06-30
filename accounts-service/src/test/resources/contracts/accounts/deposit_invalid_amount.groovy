package contracts.accounts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
	description("reject deposit with invalid amount")
	request {
		method POST()
		url '/internal/accounts/user1/deposit'
		headers {
			header('Authorization', 'Bearer test-token')
			contentType(applicationJson())
		}
		body([
				amount: -1
		])
	}
	response {
		status 400
	}
}
