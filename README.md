# Functional In-Memory Database

A lightweight in-memory database implemented in Scala, featuring a small relational engine with immutable data structures, composable boolean filters, and query utilities.

The project models a database as a collection of tables (CSV-like data), supports common table operations (insert/delete/update/select/sort), and includes relational operators such as **cartesian product** and a **join** with custom merge rules.

---

## Features

### Core data model
- **Row**: `Map[String, String]`
- **Table**: `(name: String, data: List[Row])`
- **Database**: `List[Table]`
- All operations return **new instances** (immutable / functional style).

### Table operations
- `insert(row)` / `delete(row)`
- `select(columns)`
- `sort(column, ascending = true)`
- `filter(condition)`
- `update(condition, updates)`
- `apply(index)` indexing for rows

### Relational operators
- **Cartesian product** between two tables:
  - Produces prefixed headers: `TableA.col`, `TableB.col`
- **Join** between two tables by key columns:
  - Handles overlapping column names
  - Supports custom value merge semantics (see below)

### Filter / query DSL
Composable boolean conditions:
- `===` equality between conditions (logical equivalence)
- `&&` conjunction, `||` disjunction
- `!cond` negation
- Higher-level combinators: `Any(...)`, `All(...)`

Example:
```scala
val cond =
  Field("age", _.toIntOption.exists(_ > 25)) &&
  Field("city", Set("Bucharest", "Cluj").contains)
