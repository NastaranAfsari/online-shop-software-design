# Repository operations (Phase 3)

These operations were collected from the use cases in [layer-design.md](layer-design.md). An operation
exists only if a use case needs it now, so not every repository can create, read, change and delete.

## Meaning of a result

The meaning is the same for every caller. The service decides what to do with it.

| Result | How the caller sees it | Meaning |
|---|---|---|
| Success | the object, a list, or `true` | the search or the change is complete |
| Empty | empty `Optional`, empty list, or `false` | the search is complete and nothing matches |
| Access error | `DataAccessException` | the search or the change could not be completed, so nothing is known about the data |

An empty result is never used for an access error, and `null` is never returned.
After `save` or `delete` returns, every later search sees the new state.

## UserRepository

A user is stored together with their addresses and shopping cart.

| Operation | Input | Success | Empty | Needed by |
|---|---|---|---|---|
| `save` | user | the stored user | - | register, edit profile, manage addresses, change cart, place order, reset password |
| `findByEmail` | email | the user | empty `Optional` | register, edit profile, log in, recover password |
| `findByPhone` | phone number | the user | empty `Optional` | register, edit profile, log in, recover password |
| `findByIdentifier` | email or phone number | the user | empty `Optional` | log in, recover password |
| `existsByRole` | role | `true` | `false` | create the first admin at start-up |

## PasswordResetTokenRepository

| Operation | Input | Success | Empty | Needed by |
|---|---|---|---|---|
| `save` | user ID, code | the code replaces the previous one | - | request recovery code |
| `findByUserId` | user ID | the code, possibly expired | empty `Optional` | reset password |
| `deleteByUserId` | user ID | the code no longer exists | nothing to delete, no error | reset password |

## CategoryRepository

| Operation | Input | Success | Empty | Needed by |
|---|---|---|---|---|
| `save` | category | the stored category | - | add category, enable/disable category |
| `findById` | category ID | the category | empty `Optional` | browse by category, filter products, add product, enable/disable category |
| `findByName` | name | the category | empty `Optional` | add category |
| `findAll` | - | all categories | empty list | add product, enable/disable category |
| `findActive` | - | active categories | empty list | browse by category, filter products |

## ProductRepository

A product is stored together with its reviews and stock history.

| Operation | Input | Success | Empty | Needed by |
|---|---|---|---|---|
| `save` | product | the stored product | - | add, edit, enable/disable product, change stock, pay order, cancel paid order, rate, comment |
| `findById` | product ID | the product, active or inactive | empty `Optional` | product details, add to cart, rate, comment, pay order, cancel paid order, edit, enable/disable product, change stock, stock history |
| `findAll` | - | all products | empty list | view all products |
| `findAllOrderedByStock` | - | all products, lowest stock first | empty list | view inventory |
| `findActive` | - | active products | empty list | browse products, search with an empty keyword |
| `findActiveByCategoryId` | category ID | active products of the category | empty list | browse by category |
| `findActiveByKeyword` | text | active products that contain the text | empty list | search products |
| `findActiveByFilter` | filter, sort option or `null` | matching active products in this order | empty list | filter and sort products |

## OrderRepository

An order is stored together with its items and payments.

| Operation | Input | Success | Empty | Needed by |
|---|---|---|---|---|
| `save` | order | the stored order | - | place order, pay order, cancel order, update order status |
| `findById` | order ID | the order | empty `Optional` | order details, pay order, cancel order, update order status |
| `findAll` | - | all orders | empty list | view orders |
| `findByUserId` | user ID | orders of the user | empty list | my orders |
| `findByStatus` | status | orders with this status | empty list | view orders filtered by status |
| `existsByUserAndProduct` | user ID, product ID, accepted statuses | `true` | `false` | rate product, comment on product |

`existsByUserAndProduct` gets the accepted statuses from `OrderService`. The repository only searches;
the rule "a customer has bought the product when the order is paid, shipped or delivered" stays in the service.
