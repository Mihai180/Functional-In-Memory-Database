object Queries {
  def query_1(db: Database, ageLimit: Int, cities: List[String]): Option[Table] = {
    // Selectez doar tabelul Customers din baza de date
    db.selectTables(List("Customers")).map {
      db1 =>
      val customers: Table = db1(0)
      // Definesc condiția de filtrare: age > ageLimit && city aparține lui cities
      val filterCond: FilterCond = And(Field("age", s => s.toIntOption.exists(_ > ageLimit)), Field("city", s => cities.contains(s))
      )
      // Aplic filtrul, apoi sortez crescător după id
      customers.filter(filterCond).sort("id")
    }
  }

  def query_2(db: Database, date: String, employeeID: Int): Option[Table] = {
    // Selectez doar tabelul Orders din baza de date
    db.selectTables(List("Orders")).map { db1 =>
      val orders: Table = db1(0)
      // Filtrez comenzile după: date > input_date && employee_id != input_id
      val filterCond: FilterCond = And(Field("date", d => d > date), Field("employee_id", id => id != employeeID.toString)
      )
      // Aplic filtrul, selectez doar câmpurile dorite și sortez descrescător după cost
      orders.filter(filterCond).select(List("order_id", "cost")).sort("cost", ascending = false)
    }
  }

  def query_3(db: Database, minCost: Int): Option[Table] = {
    // Selectez tabelele Customers și Orders din baza de date
    db.selectTables(List("Customers", "Orders")).map { db1 =>
      val customers: Table = db1(0)
      val orders: Table = db1(1)
      // Păstrez doar comenzile cu cost mai mare decât minCost
      val bigOrders: Table = orders.filter(Field("cost", c => c.toIntOption.exists(_ > minCost)))
      // Fac join pe customer_id și selectez câmpurile relevante
      customers.join(bigOrders)("customer_id", "customer_id").select(List("order_id", "employee_id", "cost")).sort("employee_id")
    }
  }
}
