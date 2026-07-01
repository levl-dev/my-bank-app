package contracts.accounts

import org.springframework.cloud.contract.spec.Contract

Contract.make {
	description("return not found for missing account")
	request {
		method POST()
		url '/internal/accounts/missing/deposit'
		headers {
			header('Authorization', 'Bearer test-token')
			contentType(applicationJson())
		}
		body([
				amount: 100.00
		])
	}
	response {
		status 404
	}
}
