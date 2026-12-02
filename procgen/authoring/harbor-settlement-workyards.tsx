<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="harbor-settlement-workyards" columns="0" tilewidth="107" tileheight="73" tilecount="4">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-net-mending-yard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-net-mending-yard.png" width="107" height="60" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="36" width="4" height="11" />
      <object id="2" name="contact" type="foundation" x="42" y="36" width="4" height="11" />
      <object id="3" name="contact" type="foundation" x="48" y="41" width="27" height="10" />
      <object id="4" name="contact" type="foundation" x="85" y="45" width="11" height="6" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-harbormasters-cargo" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-harbormasters-cargo.png" width="66" height="66" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="33" width="20" height="16" />
      <object id="2" name="contact" type="foundation" x="12" y="48" width="44" height="14" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-riggers-coil" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-riggers-coil.png" width="88" height="55" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="28" width="29" height="15" />
      <object id="2" name="contact" type="round" x="36" y="31" width="13" height="14">
        <ellipse />
      </object>
      <object id="3" name="contact" type="foundation" x="55" y="34" width="30" height="10" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-quay-teamsters" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-quay-teamsters.png" width="105" height="73" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="46" width="51" height="15" />
      <object id="2" name="contact" type="foundation" x="64" y="55" width="36" height="14" />
    </objectgroup>
  </tile>
</tileset>
