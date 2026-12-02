<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="grassland-details" columns="0" tilewidth="64" tileheight="64" tilecount="12">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-vermilion-seedling.png" width="21" height="14" />
  </tile>
  <tile id="1">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-yellow-seedling.png" width="21" height="14" />
  </tile>
  <tile id="2">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-rose-seedling.png" width="21" height="14" />
  </tile>
  <tile id="3">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-jade-seedling.png" width="21" height="14" />
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="grassland-fingerpost" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-fingerpost.png" width="64" height="64" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="28" y="56" width="8" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="grassland-park-marker" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-park-marker.png" width="31" height="55" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="13" y="48" width="8" height="5">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="grassland-boundary-peg" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-boundary-peg.png" width="12" height="52" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="45" width="8" height="5">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="7">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-sunken-setts.png" width="60" height="53" />
  </tile>
  <tile id="8">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-exposed-cobble.png" width="23" height="25" />
  </tile>
  <tile id="9">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-split-cobbles.png" width="30" height="28" />
  </tile>
  <tile id="10">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-weathered-cobbles.png" width="29" height="20" />
  </tile>
  <tile id="11">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/grassland-worn-cobbles.png" width="30" height="30" />
  </tile>
</tileset>
