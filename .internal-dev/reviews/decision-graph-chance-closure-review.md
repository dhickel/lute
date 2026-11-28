# Decision graph chance closure and Java sealing

## Scope
Reviewed the working-tree decision graph, focusing on `DecisionNode.ChanceDecision` and its sealed hierarchy.

## Findings
`ChanceDecision` captures the effectively final constructor parameter `chancePct` and draws from 0–99 each time its predicate runs. This is a gate, not a weighted child selector. Java 25 accepts the local lambda before `super` in this constructor. Direct compilation of the package reports two hierarchy errors: `RootNode` is missing from `Node`'s explicit permits list, and `ActionNode` is sealed with no subclasses.

## Risk Assessment
A non-static nested class unnecessarily requires an enclosing `DecisionNode`. Repeated evaluation rerolls the gate; a per-thought percentage does not mean a per-frame percentage. Mutable edge exposure separately allows bypassing node topology rules.

## Recommendations
Make the nested class `static final` if retaining a distinct type, or compose a probability predicate into a normal decision node when no distinct type is needed. Add `RootNode` to the permits list and make both terminal classes (`RootNode` and `ActionNode`) final if they have no subclasses.

## Follow-ups
A temporary copy compiled with Java 25 after the hierarchy-only fixes. Working-tree Java files were not edited. Add deterministic chance tests if probability behavior becomes a contract.
