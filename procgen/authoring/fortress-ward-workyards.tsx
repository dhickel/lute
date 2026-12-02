<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fortress-ward-workyards" columns="0" tilewidth="131" tileheight="105" tilecount="2">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-keeper-arms-rack" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-keeper-arms-rack.png" width="131" height="105" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="77" width="125" height="24" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-quartermaster-stores" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-quartermaster-stores.png" width="82" height="70" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="34" width="13" height="18" />
      <object id="2" name="contact" type="foundation" x="18" y="48" width="27" height="18" />
      <object id="3" name="contact" type="foundation" x="38" y="33" width="19" height="17" />
      <object id="4" name="contact" type="round" x="54" y="49" width="15" height="15">
        <ellipse />
      </object>
      <object id="5" name="contact" type="round" x="67" y="39" width="13" height="14">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
