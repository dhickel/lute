<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="harbor-settlement-lights" columns="0" tilewidth="38" tileheight="153" tilecount="2">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-deepwater-beacon" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-deepwater-beacon.png" width="38" height="153" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="2" y="132" width="34" height="17">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-quay-lantern" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-quay-lantern.png" width="38" height="98" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="2" y="77" width="34" height="17">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
