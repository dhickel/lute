## Summary
The one-frame pursuit assertion intermittently rejects a correctly accelerating enemy.

## Scope
Existing desktop map travel test; not introduced by procgen.

## Reproduction
Run `./gradlew --offline :lwjgl3:mapTravelTest` repeatedly with matching local assets. On baseline c42c941, five runs passed and the sixth failed at MapTravelTest.java:697.

## Expected
Verify pursuit independently of preceding wander momentum.

## Actual
The enemy engaged and accelerated right (x velocity −4.10 to −1.43) but was still moving left after one frame.

## Evidence
Same assertion on master and demo branch. Archived master used byte-identical assets. See https://github.com/dhickel/lute/issues/71.

## Impact
False-negative desktop regression gate.

## Status
Open, unrelated to the procgen branch.

## Next Action
Isolate initial velocity or verify rightward acceleration before requiring positive velocity.
