# Layer design (Phase 3)

The shop is organised in three layers. Calls go in one direction only:

```
Controller  ->  Service  ->  Repository
```

| Layer | Package | Responsible for | Not allowed to |
|---|---|---|---|
| Controller | `shop.controller` | Read the input, check its format, convert it, call one or more service methods, show the result | Use a repository, decide application rules |
| Service | `shop.service` | Carry out the use case step by step, check the application rules, decide whether to continue or stop | Read from or print to the console, know how the data is stored |
| Repository | `shop.repository` | Search and store the objects of the project behind an interface | Decide application rules, print messages |

The classes in `shop.model` (for example `Order`, `Cart`, `Product`) are used by all three layers.
They protect their own data: an address always has a 10-digit postal code, and an order can only be
canceled while its status allows it. `Main` creates all objects and connects them.

## Format check or application rule?

| Question | Kind of check | Layer |
|---|---|---|
| Does the text look like an ID? Is it a number? Is the menu choice in the list? | Format of the input | Controller |
| Does an order with this ID exist? | Search | Repository searches, service decides what an empty result means |
| Does the order belong to this customer? Can it still be paid? | Application rule | Service |

Example, *show order details*: `OrderController` checks that the text has the format of an ID,
`OrderRepository` searches for the order, and `OrderService` checks that the customer may see it.

## 1. Accounts and profile

| Use case | The user wants to | Input | Rules | Data read / stored |
|---|---|---|---|---|
| Register | create a customer account | name, email and/or phone, password | email or phone is required; each belongs to one user only; password has at least 6 characters; the role is always customer | read user by email and phone / store user |
| Log in | enter the account | email or phone, password | the password must match; the same message is shown for every failure | read user by email or phone |
| Log out | leave the account | - | - | - |
| Request recovery code | get a one-time code | email or phone | the user must exist; the code is valid for 10 minutes | read user / store code |
| Reset password | set a new password | code, new password twice | the code is correct and not expired and works only once; password has at least 6 characters | read user and code / store user, delete code |
| View profile | see own data | - | must be logged in; the password is never shown | - (user of the session) |
| Edit profile | change name, email or phone | new values, empty keeps the old one | email and phone stay unique; one of them is required | read user by email and phone / store user |
| Manage addresses | add, edit, delete an address or choose the default | address fields or a choice from the list | titles are unique for a user; there is exactly one default address | store user |

| Use case | Controller | Service | Repository |
|---|---|---|---|
| Register | `AuthController` reads the fields | `AuthService` checks the rules and hashes the password | `UserRepository.findByEmail`, `findByPhone`, `save` |
| Log in | `AuthController` reads the fields, greets the user | `AuthService` compares the password and starts the session | `UserRepository.findByIdentifier` |
| Log out | `AuthController` shows the message | `AuthService` ends the session | - |
| Request recovery code | `AuthController` reads the email or phone, shows the simulated message | `PasswordRecoveryService` creates the code | `UserRepository.findByIdentifier`, `PasswordResetTokenRepository.save` |
| Reset password | `AuthController` checks that both entries of the new password are equal | `PasswordRecoveryService` checks the code and changes the password | `PasswordResetTokenRepository.findByUserId`, `deleteByUserId`, `UserRepository.findByIdentifier`, `save` |
| View profile | `ProfileController` shows the profile | `UserSession` gives the logged-in user | - |
| Edit profile | `ProfileController` reads the new values | `ProfileService` keeps empty values and checks uniqueness | `UserRepository.findByEmail`, `findByPhone`, `save` |
| Manage addresses | `ProfileController` reads the fields and builds the `Address` | `ProfileService` changes the address book of the user | `UserRepository.save` |

## 2. Catalog and reviews

| Use case | The user wants to | Input | Rules | Data read / stored |
|---|---|---|---|---|
| Browse products | see all products | - | only active products | read active products |
| Browse by category | see one category | choice from the list | only active categories and active products | read active categories, active products of the category |
| Search | find products by text | keyword | at most 100 characters; empty shows all; only active products | read active products by keyword |
| Filter and sort | narrow the list down | category, price range, brand, rating, availability, order | minimum price is not above maximum price; rating is 1 to 5; only active products | read active categories, active products by filter |
| Product details | see one product with comments | product ID | the product must exist; only the first name of a reviewer is shown | read product |
| Rate / comment | review a product | product ID, score or text | only customers who paid for the product; score is 1 to 5; text has at most 500 characters; one review per user | read product, look for a paid order / store product |

| Use case | Controller | Service | Repository |
|---|---|---|---|
| Browse products | `ProductController` shows the table | `ProductService` asks for active products | `ProductRepository.findActive` |
| Browse by category | `ProductController` shows the categories, checks the choice | `ProductService` checks that the category exists and is active | `CategoryRepository.findActive`, `findById`, `ProductRepository.findActiveByCategoryId` |
| Search | `ProductController` reads the keyword | `ProductService` checks the length, decides what an empty keyword means | `ProductRepository.findActiveByKeyword`, `findActive` |
| Filter and sort | `ProductController` checks the numbers and choices, builds the `ProductFilter` | `ProductService` checks that the category exists | `CategoryRepository.findActive`, `findById`, `ProductRepository.findActiveByFilter` |
| Product details | `ProductController` checks the ID format, shows the product | `ProductService` decides what a missing product means; `ReviewService` gives the comments | `ProductRepository.findById` |
| Rate / comment | `ProductController` checks the ID format, reads the score or text | `ReviewService` checks that the customer bought the product, adds or replaces the review | `ProductRepository.findById`, `save`, `OrderRepository.existsByUserAndProduct` |

## 3. Shopping cart

A cart belongs to one user and is stored together with that user.

| Use case | The user wants to | Input | Rules | Data read / stored |
|---|---|---|---|---|
| View cart | see items and total | - | customers only, own cart | - (cart of the user) |
| Add product | put a product in the cart | product ID, quantity | the product exists and is active; quantity is positive and not above the stock | read product / store user |
| Change quantity | set an exact quantity | product ID, quantity | the product is in the cart and active; quantity is positive and not above the stock | store user |
| Remove product | decrease by one or remove | product ID, choice | the product is in the cart; at zero the item disappears | store user |
| Clear cart | empty the cart | confirmation | customers only | store user |

| Use case | Controller | Service | Repository |
|---|---|---|---|
| View cart | `CartController` shows the cart | `CartService` returns the cart of the customer | - |
| Add product | `CartController` checks the ID format and the number | `CartService` finds the product and adds it to the cart | `ProductRepository.findById`, `UserRepository.save` |
| Change quantity | `CartController` checks the ID format and the number | `CartService` changes the cart | `UserRepository.save` |
| Remove product | `CartController` checks the ID format and the choice | `CartService` decreases or removes the item | `UserRepository.save` |
| Clear cart | `CartController` asks for confirmation | `CartService` empties the cart | `UserRepository.save` |

## 4. Orders and payment

| Use case | The user wants to | Input | Rules | Data read / stored |
|---|---|---|---|---|
| Place order | order the cart | choice of a delivery address | the cart is not empty; the address belongs to the user; every product is active and in stock; the system calculates the total | store order, store user (empty cart) |
| Pay order | pay a pending order | order ID, payment method | own order; only pending orders; the gateway approved; the amount is equal to the total; a transaction reference exists; enough stock | read order and products / store products (stock) and order |
| My orders | see own orders | - | customers only | read orders of the user |
| Order details | see one order | order ID | a customer sees only own orders | read order |
| Cancel order | cancel a pending order | order ID, confirmation | own order; a customer can cancel only pending orders | read order / store order |

| Use case | Controller | Service | Repository |
|---|---|---|---|
| Place order | `OrderController` shows cart and addresses, checks the choice | `OrderService` checks the rules, creates the order, empties the cart | `OrderRepository.save`, `UserRepository.save` |
| Pay order | `OrderController` checks the ID format, reads the method, shows the result | `PaymentService` checks that the order can be paid, calls the gateway, verifies the answer; `InventoryService` reduces the stock | `OrderRepository.findById`, `save`, `ProductRepository.findById`, `save` |
| My orders | `OrderController` shows the list | `OrderService` asks for the orders of the customer | `OrderRepository.findByUserId` |
| Order details | `OrderController` checks the ID format, shows the order | `OrderService` checks who may see the order | `OrderRepository.findById` |
| Cancel order | `OrderController` checks the ID format, asks for confirmation | `OrderService` checks owner and status, cancels the order | `OrderRepository.findById`, `save` |

## 5. Administration

Every use case in this section is allowed for admins only. The service checks this.

| Use case | The admin wants to | Input | Rules | Data read / stored |
|---|---|---|---|---|
| Add category | create a category | name, description | the name is required and unique | read category by name / store category |
| Enable / disable category | show or hide a category | choice from the list | the category must exist | read categories / store category |
| Add product | create a product | category, title, description, brand, price, stock | the category must exist; the title is required; price and stock are not negative | read categories / store product |
| Edit product | change a product | product ID, new values, empty keeps the old one | the product must exist; same limits as above | read product / store product |
| Enable / disable product | show or hide a product | product ID | the product must exist; old orders keep their data | read product / store product |
| View all products | see the full catalog | - | active and inactive products | read all products |
| View inventory | see the stock | - | lowest stock first | read all products ordered by stock |
| Change stock | increase, decrease or set the stock | product ID, number, reason | the stock never becomes negative; every change is logged | read product / store product |
| Stock history | see the stock changes | product ID | the product must exist | read product |
| View orders | see all orders | status or nothing | - | read all orders or orders by status |
| Order details | see any order | order ID | the order must exist; the transaction reference is masked | read order |
| Update order status | move an order forward or cancel it | order ID, choice | only allowed next statuses; *paid* is set only by a payment; canceling a paid order refunds it and returns the stock | read order / store order, store products after a refund |

| Use case | Controller | Service | Repository |
|---|---|---|---|
| Add category | `AdminController` reads the fields | `ProductService` checks that the name is new | `CategoryRepository.findByName`, `save` |
| Enable / disable category | `AdminController` shows the list, checks the choice | `ProductService` switches the state | `CategoryRepository.findAll`, `findById`, `save` |
| Add product | `AdminController` checks the choice and the numbers | `ProductService` finds the category and creates the product | `CategoryRepository.findAll`, `findById`, `ProductRepository.save` |
| Edit product | `AdminController` checks the ID format and the numbers | `ProductService` keeps empty values, checks and applies the changes | `ProductRepository.findById`, `save` |
| Enable / disable product | `AdminController` checks the ID format | `ProductService` switches the state | `ProductRepository.findById`, `save` |
| View all products | `AdminController` shows the table | `ProductService` asks for all products | `ProductRepository.findAll` |
| View inventory | `AdminController` shows the table | `InventoryService` asks for the products | `ProductRepository.findAllOrderedByStock` |
| Change stock | `AdminController` checks the ID format, the choice and the number | `InventoryService` changes the stock and logs who did it | `ProductRepository.findById`, `save` |
| Stock history | `AdminController` checks the ID format, shows the list | `InventoryService` returns the history | `ProductRepository.findById` |
| View orders | `AdminController` checks the chosen status, shows the list | `OrderService` asks for the orders | `OrderRepository.findAll`, `findByStatus` |
| Order details | `AdminController` checks the ID format, shows the order | `OrderService` decides what a missing order means | `OrderRepository.findById` |
| Update order status | `AdminController` checks the ID format and the choice | `OrderService` offers and checks the allowed statuses; `InventoryService` returns the stock | `OrderRepository.findById`, `save`, `ProductRepository.findById`, `save` |

At start-up `Main` also creates the first admin. `AuthService` allows this only while no admin exists
(`UserRepository.existsByRole`).
