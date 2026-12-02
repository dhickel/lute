<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="snowy-lands-details" columns="0" tilewidth="64" tileheight="64" tilecount="5">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-lichen-bush.png" width="32" height="26" />
  </tile>
  <tile id="1">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-sparse-heath.png" width="31" height="16" />
  </tile>
  <tile id="2">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-creeping-juniper.png" width="31" height="16" />
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-tundra-fingerpost" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-tundra-fingerpost.png" width="64" height="64" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="28" y="56" width="8" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-winter-wayboard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-winter-wayboard.png" width="31" height="55" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="13" y="48" width="8" height="5">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
