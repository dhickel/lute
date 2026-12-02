<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="timber-market-commons" columns="0" tilewidth="67" tileheight="67" tilecount="3">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-guild-notary" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-guild-notary.png" width="58" height="52" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="38" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="42" y="38" width="3" height="8" />
      <object id="3" name="contact" type="foundation" x="47" y="41" width="3" height="9" />
      <object id="4" name="contact" type="foundation" x="55" y="41" width="3" height="9" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-market-well-head" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-market-well-head.png" width="67" height="67" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="46" width="40" height="17" />
      <object id="2" name="contact" type="foundation" x="9" y="30" width="10" height="17" />
      <object id="3" name="contact" type="foundation" x="37" y="26" width="11" height="19" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-parish-bench" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-parish-bench.png" width="49" height="38" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="28" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="44" y="28" width="3" height="8" />
    </objectgroup>
  </tile>
</tileset>
