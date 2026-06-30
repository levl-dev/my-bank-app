package contracts.accounts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
	description("reject withdrawal when balance is insufficient")
	request {
		method POST()
		url '/internal/accounts/user1/withdraw'
		headers {
			header('Authorization', 'Bearer test-token')
			contentType(applicationJson())
		}
		body([
				amount: 1000.00
		])
	}
	response {
		status 400
	}
}
