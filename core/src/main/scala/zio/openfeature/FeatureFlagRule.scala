package zio.openfeature

import zio.IO

sealed trait FeatureFlagRule[A] {
  def and[B](other: FeatureFlagRule[B]): FeatureFlagRule[Unit] = FeatureFlagAndRule(this, other)
  def or[B](other: FeatureFlagRule[B]): FeatureFlagRule[Unit] = FeatureFlagOrRule(this, other)
  def not: FeatureFlagRule[Unit] = FeatureFlagNotRule(this)
}

sealed trait CompositeFeatureFlagRule extends FeatureFlagRule[Unit]
sealed trait SimpleFeatureFlagRule[A] extends FeatureFlagRule[A] {
  val name: String
  val predicate: FeatureFlagRulePredicate[A]
}

case class FeatureFlagAndRule[A, B](left: FeatureFlagRule[A], right: FeatureFlagRule[B]) extends CompositeFeatureFlagRule
case class FeatureFlagOrRule[A, B](left: FeatureFlagRule[A], right: FeatureFlagRule[B]) extends CompositeFeatureFlagRule
case class FeatureFlagAnyOfRule[A](rules: FeatureFlagRule[A]*) extends CompositeFeatureFlagRule
case class FeatureFlagAllOfRule[A](rules: FeatureFlagRule[A]*) extends CompositeFeatureFlagRule
case class FeatureFlagNotRule[A](rule: FeatureFlagRule[A]) extends CompositeFeatureFlagRule

sealed trait FeatureFlagRulePredicate[A] {
  def isDefined: IO[FeatureFlagError, Boolean]
  def satisfies(f: A => Boolean): IO[FeatureFlagError, Boolean]
}

case class FeatureFlagIntRule(name: String, predicate: FeatureFlagRulePredicate[Int]) extends SimpleFeatureFlagRule[Int]
case class FeatureFlagDoubleRule(name: String, predicate: FeatureFlagRulePredicate[Double]) extends SimpleFeatureFlagRule[Double]
case class FeatureFlagStringRule(name: String, predicate: FeatureFlagRulePredicate[String]) extends SimpleFeatureFlagRule[String]
case class FeatureFlagBooleanRule(name: String, , predicate: FeatureFlagRulePredicate[Boolean]) extends SimpleFeatureFlagRule[Boolean]


object FeatureFlagRule {

}
