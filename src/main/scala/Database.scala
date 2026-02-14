case class Database(tables: List[Table]) {
  // TODO 3.0
  // Concatenează toate tabelele din baza de date într-un singur string,
  // separate prin două linii noi ("\n\n")
  override def toString: String = tables.map(_.toString).mkString("\n\n")

  // TODO 3.1
  // Adaugă un nou tabel cu numele specificat, dacă nu există deja
  // Noul tabel va fi inițial gol
  def insert(tableName: String): Database = {
    if (tables.exists(_.name == tableName)) this
    else this.copy(tables = tables :+ Table(tableName, List()))
  }

  // TODO 3.2
  // Înlocuiește un tabel existent cu un altul, cu același nume
  // Dacă tabelul nu există, baza de date rămâne neschimbată
  def update(tableName: String, newTable: Table): Database = {
    if (tables.exists(_.name == tableName)) {
      this.copy(tables = tables.map(t => if (t.name == tableName) newTable else t))
    } else this
  }
  // TODO 3.3
  // Elimină un tabel cu numele dat, dacă există
  def delete(tableName: String): Database = {
    if (tables.exists(_.name == tableName)) {
      this.copy(tables = tables.filterNot(_.name == tableName))
    } else this
  }

  // TODO 3.4
  // Selectează doar tabelele al căror nume se află în lista dată
  // Returnează Some(Database) dacă toate tabelele au fost găsite,
  // altfel returnează None
  def selectTables(tableNames: List[String]): Option[Database] = {
    val selected: List[Table] = tables.filter(t => tableNames.contains(t.name))
    if (selected.map(_.name).toSet == tableNames.toSet) Some(Database(selected))  // Verifică dacă toate numele cerute au fost găsite
    else None
  }

  // TODO 3.5
  // Implement indexing here
  def apply(index: Int): Table = tables(index)
}
