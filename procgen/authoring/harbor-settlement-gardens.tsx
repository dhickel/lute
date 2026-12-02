<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="harbor-settlement-gardens" columns="0" tilewidth="91" tileheight="38" tilecount="1">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-quay-herb-box" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-quay-herb-box.png" width="91" height="38" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="9" y="28" width="30" height="5" />
      <object id="2" name="contact" type="foundation" x="47" y="28" width="29" height="5" />
      <object id="3" name="contact" type="foundation" x="76" y="23" width="3" height="7" />
      <object id="4" name="contact" type="foundation" x="86" y="23" width="3" height="7" />
    </objectgroup>
  </tile>
</tileset>
