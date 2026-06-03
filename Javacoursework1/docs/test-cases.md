- Function: Authentication [cite: 426]
- Input: Admin ID "A001", Password "admin123"
- Expected: Redirect to Admin Menu with full CRUD access [cite: 426]
- Actual: Redirected to Admin Menu successfully.
- Result: Pass

## TC02: Interface Search Polymorphism
- Function: Player Lookup [cite: 426]
- Input: Global Search Keyword "MAGE"
- Expected: Searchable interface filter matches and lists all Mage heroes [cite: 75]
- Actual: Displayed all qualified heroes correctly.
- Result: Pass

## TC03: Data Persistence Verification
- Function: File I/O [cite: 426]
- Input: Modify player level and exit program
- Expected: Data automatically serialized back to players.txt [cite: 59]
- Actual: Text files successfully updated on disk.
- Result: Pass
