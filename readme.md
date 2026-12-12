
![img_1.png](img_1.png)
Let's understand step by step.

Step 1: Login request

Frontend sends username and password.

Step 2: Database validation

Spring Boot checks the user in MySQL and validates the password using BCrypt.

Step 3: Generate JWT

After successful authentication, the backend generates a signed JWT token.

Step 4: Return token

Backend sends the token to the frontend.

Step 5: Access API

Frontend sends the token in the Authorization header.

Step 6: Validate token

Spring Security validates:
- Token signature.
- Token expiration.
- Token validity.
  Step 7: Access granted

If the token is valid and the user has the required authority, the API executes


. Internal structure of JWT
JWT consists of three parts:

**Header**
.
**Payload**
.
**Signature**


**JWT = Header.Payload.Signature**

A. Header
Contains token type and signing algorithm.

{
"alg": "HS256",
"typ": "JWT"
}

- HS256: HMAC SHA-256 signing algorithm.
- JWT: Token type.
-
-
B. Payload

-
Contains user information and claims.
-
{
"sub": "akhil@gmail.com",
"role": "ROLE_USER",
"iat": 1765500000,
"exp": 1765503600
}
-
- sub: Subject (username).
- role: User role.
- iat: Issued at.
- exp: Expiration time.

C. Signature

Signature is used to verify that the token has not been modified.

For HS256, conceptually:

HMAC-SHA256(
Base64Url(Header) + "." + Base64Url(Payload),
SecretKey
)