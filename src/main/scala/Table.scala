
type Row = Map[String, String]
type Tabular = List[Row]

case class Table (tableName: String, tableData: Tabular) {
  
  // TODO 1.0
  def header: List[String] = {  // Extrag header-ul tabelei (numele coloanelor)
    if (tableData.isEmpty) Nil
    else tableData.head.keys.toList
  }
  def data: Tabular = tableData  // Extrag datele tabelei (rândurile)
  def name: String = tableName  // Extrag numele tabelei


  // TODO 1.1
  override def toString: String = {
    val cols: List[String] = header // Extrag header-ul tabelei (numele coloanelor)
    val rows: List[String] = tableData.map {
      // Pentru fiecare coloană din antet, extrag valoarea corespunzătoare din rând, dacă nu există, pun un șir gol
      row => cols.map(col => row.getOrElse(col, "")).mkString(",")
    }
    // Concatenez antetul cu rândurile
    (cols.mkString(",") +: rows).mkString("\n")
  }

  // TODO 1.3
  // Verific dacă rândul există deja în datele tabelului
  // Dacă rândul există, returnează tabelul neschimbat
  // Altfel, adaugă rândul la sfârșitul listei și returnează un nou tabel
  def insert(row: Row): Table = {
    if (tableData.contains(row)) this
    else this.copy(tableData = tableData :+ row)
  }

  // TODO 1.4
  // Șterge din tabel toate rândurile care sunt exact egale cu cel dat ca parametru
  // Returnează un nou obiect Table cu rândurile filtrate
  def delete(row: Row): Table = {
    this.copy(tableData = tableData.filterNot(_ == row))
  }

  // TODO 1.5
  // Sortează rândurile tabelului după coloana specificată
  // Dacă ascending este true, ordinea va fi crescătoare; altfel, descrescătoare
  def sort(column: String, ascending: Boolean = true): Table = {
    val sortedData: Tabular = tableData.sortBy(_.getOrElse(column, ""))
    val sorted = if (ascending) sortedData else sortedData.reverse
    this.copy(tableData = sorted)
  }

  // TODO 1.6
  // Returnează un nou tabel care conține doar coloanele specificate din fiecare rând
  def select(columns: List[String]): Table = {
    val newData: Tabular = tableData.map(row => columns.map(col => col -> row.getOrElse(col, "")).toMap)
    this.copy(tableData = newData)
  }

  // TODO 1.7
  // Construiti headerele noi concatenand numele tabelei la headere
  // Returnează produsul cartezian dintre tabelul curent și alt tabel primit ca parametru
  // Fiecare coloană din rezultatul final va avea prefixul cu numele tabelei de unde provine
  def cartesianProduct(otherTable: Table): Table = {
    // Prefix folosit pentru coloanele din primul tabel (this)
    val prefixA: String = this.tableName + "."
    // Prefix folosit pentru coloanele din al doilea tabel (otherTable)
    val prefixB: String = otherTable.tableName + "."
    
    val newData: Tabular = tableData.flatMap {
      // Pentru fiecare rând rowA din tabelul curent (this)
      rowA => otherTable.tableData.map {
        // Îl combin cu fiecare rând rowB din celălalt tabel (otherTable)
        // Pun ca prefix cheile (coloanele) din rowA cu numele tabelei A urmat de '.'
        rowB => val prefixedRowA: Row = rowA.map {
          case (key, value) => (prefixA + key, value)
        }  // Pun ca prefix cheile (coloanele) din rowB cu numele tabelei B urmat de '.'
        val prefixedRowB: Row = rowB.map {
          case (key, value) => (prefixB + key, value)
        }
        // Combin cele două rânduri într-unul singur
        prefixedRowA ++ prefixedRowB
      }
    }
    // Creez noul obiect Table cu numele rezultat și datele combinate
    Table (s"${this.tableName}_X_${otherTable.tableName}", newData)
  }
  
  // TODO 1.8
  // Realizează o operație de JOIN între două tabele, pe baza a două coloane specificate (una din fiecare tabel)
  // Reguli de combinare:
  // - Valorile identice se păstrează o singură dată
  // - Valorile diferite se combină cu “;”
  // - Dacă într-o tabelă valoarea este "" și cealaltă tabelă are o valoare, se păstrează valoarea din cealaltă tabelă
  // - Dacă ambele tabele au valori goale, se păstrează "" (gol)
  def join(other: Table)(col1: String, col2: String): Table = {
    // 1. Pregătirea antetelor pentru tabelul rezultat
    val headerA: List[String] = header.filterNot(_ == col1)  // Coloanele din A fără cheia join
    val headerB: List[String] = other.header.filterNot(_ == col2)  // Coloanele din B fără cheia join
    val common: List[String] = headerA.intersect(headerB)  // Coloanele comune între A și B
    val A_unique: List[String] = headerA.filterNot(common.contains)  // Coloane unice în A, care nu apar și în B
    val B_unique: List[String] = headerB.filterNot(common.contains).sorted  // // Coloane unice în B, sortate alfabetic
    // Intercalez coloanele unice din B cu cele comune
    val intercalate: List[String] = B_unique.zipAll(common, "", "").flatMap {  // Combin elementele 2 câte 2, adăugând "" dacă lungimile diferă
      case (b, c) => List(b, c)  // Le transform într-o listă de 2 elemente: b, c
    }.filter(_.nonEmpty)  // Elimin elementele goale

    // Coloanele finale din tabelul rezultat: cheia + A_unique + interleaved(B_unique și common)
    val resultCols: List[String] = col1 :: (A_unique ++ intercalate)

    // 2. Gruparea rândurilor după cheia de join
    // Mapez rândurile din primul tabel după cheia col1
    val grpA: Map[String, Tabular] = tableData.groupBy(_.getOrElse(col1, ""))
    // Mapez rândurile din al doilea tabel după cheia col2
    val grpB: Map[String, Tabular] = other.tableData.groupBy(_.getOrElse(col2, ""))

    // 3. Determinarea cheilor unice și comune în ordinea originală
    // Cheile din tabelul A (în ordinea apariției)
    val keysA: List[String] = tableData.flatMap(_.get(col1)).filter(_.nonEmpty).distinct
    // Cheile din tabelul B (în ordinea apariției)
    val keysB: List[String] = other.tableData.flatMap(_.get(col2)).filter(_.nonEmpty).distinct
    // Cheile comune în ambele tabele
    val both: List[String] = keysA.filter(keysB.contains)
    // Cheile care apar doar în A
    val onlyA: List[String] = keysA.filterNot(keysB.contains)
    // Cheile care apar doar în B
    val onlyB: List[String] = keysB.filterNot(keysA.contains)
    // Toate cheile, în ordinea: comune, doar în A, doar în B
    val allKeys: List[String] = both ++ onlyA ++ onlyB

    // 4. Funcție auxiliară pentru a construi un rând combinat
    def buildRow(key: String): Row = {
      val rowsA: Tabular = grpA.getOrElse(key, Nil)
      val rowsB: Tabular = grpB.getOrElse(key, Nil)
      // Construiesc un rând nou pentru fiecare coloană din resultCols
      resultCols.map { c =>
        val v: String =
          if (c == col1) key  // Dacă este coloana de join, valoarea este cheia curentă
          else if (A_unique.contains(c))
            // Iau prima valoare non-empty din A pentru coloana c
            rowsA.flatMap(_.get(c)).filter(_.nonEmpty).headOption.getOrElse("")
          else if (B_unique.contains(c))
            // Iau prima valoare non-empty din B pentru coloana c
            rowsB.flatMap(_.get(c)).filter(_.nonEmpty).headOption.getOrElse("")
          else if (common.contains(c)) {
            // Combin valorile non-empty din A și B pentru coloanele comune
            val vals = rowsA.flatMap(_.get(c)).filter(_.nonEmpty) ++
              rowsB.flatMap(_.get(c)).filter(_.nonEmpty)
            vals.distinct.mkString(";")
          } else ""
        c -> v
      }.toMap  // Convertesc lista de perechi în Map (un rând nou)
    }

    // 5. Aplic buildRow pentru toate cheile și construiesc tabelul final
    val rows: Tabular = allKeys.map(buildRow)
    Table(s"${tableName}_JOIN_${other.tableName}", rows)
  }

  // TODO 2.3
  // Filtrează rândurile tabelului păstrându-le doar pe cele care satisfac condiția definită de FilterCond
  def filter(f: FilterCond): Table = {
    val filtered: Tabular = tableData.filter(row => f.eval(row).getOrElse(false))
    this.copy(tableData = filtered)
  }
  
  // TODO 2.4
  // Actualizează valorile din rândurile care satisfac condiția f,
  // aplicând modificările specificate în updates (Map de coloane și valori noi)
  def update(f: FilterCond, updates: Map[String, String]): Table = {
    val newData: Tabular = tableData.map {
      // Dacă rândul satisface condiția, aplic modificările din updates
      row => if (f.eval(row).getOrElse(false)) row ++ updates
      else row  // Altfel, rândul rămâne neschimbat
    }
    this.copy(tableData = newData)
  }

  // TODO 3.5
  // Implement indexing
  def apply(index: Int): Row = tableData(index)
}

object Table {
  // TODO 1.2
  // Creează un obiect Table pornind de la un șir CSV
  // Numele tabelului va fi setat cu prima coloană din header
  def fromCSV(csv: String): Table = {
    // Împart întregul string în linii
    val lines: List[String] = csv.split("\n").toList
    // Prima linie este header-ul
    val header: List[String] = lines.head.split(",").toList
    // Pentru fiecare linie rămasă, creez un rând mapând fiecare valoare la coloana sa
    val rows: Tabular = lines.tail.map {
      line => val values = line.split(",").toList
        header.zip(values).toMap
    }
    // Creez tabelul, folosind prima coloană din antet drept nume al tabelului
    Table(header.head, rows)
  }

  // TODO 1.9
  // Creează un tabel având un nume dat explicit și conținut în format CSV
  def apply(name: String, s: String): Table = {
    // Separ conținutul în linii
    val lines: List[String] = s.split("\n").toList
    // Extrag header-ul coloanelor
    val header: List[String] = lines.head.split(",").toList
    // Creez fiecare rând ca un Map între numele coloanei și valoare
    val data: Tabular = lines.tail.map {
      line => val values: List[String] = line.split(",").toList
      header.zip(values).toMap
    }
    // Creez tabelul cu numele dat și datele extrase
    Table(name, data)
  }
}