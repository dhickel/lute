<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="harbor-settlement-wares" columns="0" tilewidth="128" tileheight="72" tilecount="4">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-bait-merchants-creel" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-bait-merchants-creel.png" width="39" height="52" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="37" width="33" height="12" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-fishmongers-rack" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-fishmongers-rack.png" width="128" height="62" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="28" width="5" height="18" />
      <object id="2" name="contact" type="foundation" x="39" y="23" width="5" height="17" />
      <object id="3" name="contact" type="foundation" x="72" y="21" width="5" height="16" />
      <object id="4" name="contact" type="foundation" x="92" y="45" width="32" height="13" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-auction-catch" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-auction-catch.png" width="113" height="65" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="47" width="36" height="13" />
      <object id="2" name="contact" type="foundation" x="44" y="36" width="28" height="16" />
      <object id="3" name="contact" type="foundation" x="79" y="48" width="31" height="13" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-salt-store-pallet" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-salt-store-pallet.png" width="49" height="72" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="35" width="16" height="11" />
      <object id="2" name="contact" type="foundation" x="24" y="41" width="22" height="16" />
      <object id="3" name="contact" type="foundation" x="8" y="68" width="36" height="2" />
    </objectgroup>
  </tile>
</tileset>
