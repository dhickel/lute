<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fortress-ward-lights" columns="0" tilewidth="20" tileheight="109" tilecount="1">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-watch-cresset" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-watch-cresset.png" width="20" height="109" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="2" y="94" width="16" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
