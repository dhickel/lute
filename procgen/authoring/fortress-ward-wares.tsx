<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fortress-ward-wares" columns="0" tilewidth="64" tileheight="69" tilecount="3">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-sealwrights-display" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-sealwrights-display.png" width="64" height="69" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="50" width="60" height="16" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-garrison-breadboard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-garrison-breadboard.png" width="49" height="47" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="32" width="45" height="11" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-provost-supply-cart" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-provost-supply-cart.png" width="46" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="45" width="40" height="14" />
    </objectgroup>
  </tile>
</tileset>
