import scala.language.implicitConversions

trait FilterCond {
  def eval(r: Row): Option[Boolean]

  // TODO 2.2
  // Comparație de egalitate logică între două condiții
  def ===(other: FilterCond): FilterCond = Equal(this, other)
  // Conjuncție logică: A && B
  def &&(other: FilterCond): FilterCond = And(this, other)
  // Disjuncție logică: A || B
  def ||(other: FilterCond): FilterCond = Or(this, other)
  // Negare logică: !A
  def unary_! : FilterCond = Not(this)
}

// Reprezintă o condiție aplicată pe o singură coloană
case class Field(colName: String, predicate: String => Boolean) extends FilterCond {
  override def eval(r: Row): Option[Boolean] = r.get(colName).map(predicate)
  // Obțin valoarea coloanei colName și aplic funcția predicate pe ea
  // Dacă valoarea nu există => None
}

// Combină mai multe condiții folosind o operație booleană
case class Compound(op: (Boolean, Boolean) => Boolean, conditions: List[FilterCond]) extends FilterCond {
  override def eval(r: Row): Option[Boolean] = {
    val results: List[Option[Boolean]] = conditions.map(_.eval(r))
    if (results.contains(None)) None  // Dacă oricare evaluare este None, returnez None
    else Some(results.flatten.reduce(op))  // Aplic operația cumulativă pe listă
  }
}

// Inversarea logică a unei condiții
case class Not(f: FilterCond) extends FilterCond {
  override def eval(r: Row): Option[Boolean] = f.eval(r).map(!_)  // Inversez rezultatul evaluării
}

// Combinație de tip AND între două condiții
def And(f1: FilterCond, f2: FilterCond): FilterCond = Compound(_ && _, List(f1, f2))
// Combinație de tip OR între două condiții
def Or(f1: FilterCond, f2: FilterCond): FilterCond = Compound(_ || _, List(f1, f2))
// Compară dacă două condiții returnează același rezultat
def Equal(f1: FilterCond, f2: FilterCond): FilterCond = new FilterCond {
  override def eval(r: Row): Option[Boolean] = {
    (f1.eval(r), f2.eval(r)) match {
      case (Some(v1), Some(v2)) => Some(v1 == v2)
      case _ => None
    }
  }
}

// Returnează true dacă oricare dintre condiții este adevărată
case class Any(fs: List[FilterCond]) extends FilterCond {
  override def eval(r: Row): Option[Boolean] = {
    val results: List[Option[Boolean]] = fs.map(_.eval(r))
    if (results.exists(_.isEmpty)) None  // Dacă oricare evaluare este None, returnez None
    else Some(results.flatten.exists(identity))  // Verific dacă există cel puțin un rezultat adevărat
  }
}

// Returnează true doar dacă toate condițiile sunt adevărate
case class All(fs: List[FilterCond]) extends FilterCond {
  override def eval(r: Row): Option[Boolean] = {
    val results: List[Option[Boolean]] = fs.map(_.eval(r))
    if (results.exists(_.isEmpty)) None  // Dacă oricare evaluare este None, returnez None
    else Some(results.flatten.forall(identity))  // Verific dacă toate rezultatele sunt adevărate
  }
}