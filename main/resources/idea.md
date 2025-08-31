it worked with default condition. now what I want let me explain very clearly. first hear the idea

1. The java app is about restaurant management system
2. It will use swing for the app gui
3. It will gonna communicate with the db
4. First, User will gonna log in via their credential. (The user is the resataurant employee, not any customer)
5. After that he will see a menu with 3 buttons , which represent  3 types of operations
    1. Menu Management
    2. Inventory Management
    3. Order Management

6. In the menu management, user can
    1. Add menu item
    2. Update menu item
    3. Delete menu item

7. Each menu item will also have price for unit quantity
8. Each menu item will require certain ingridients of certain quantities to prepare a single unit. Creating a menu item will deduct those ingridient from the inventory
9. Inventory will contain all the ingridients to create a dish from the menu. 
10. Resulting less item of any ingridient will give the status not available of the menu item, also it will indicate the state which ingridents are short on hand
11. Inventory management will also incorporate
    1. Add ingriditent
    2. Update ingridient
    3. Delete ingridient

12. Order Management will show the list of menu items. 
13. Order will be placed via a user. 
14. A customer can order any unit quantity until the available limit
15. Upon odering different menu items, the order will be completed. At that the customer details like name and phone number will also be taken as input
16. After completeing taking the order a final invoice will be generated which can be used later to show daily or timely sales records