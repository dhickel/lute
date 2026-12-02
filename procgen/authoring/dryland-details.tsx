<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="dryland-details" columns="0" tilewidth="64" tileheight="64" tilecount="17">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-brown-talus.png" width="47" height="31" />
  </tile>
  <tile id="1">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-sand-spalls.png" width="41" height="31" />
  </tile>
  <tile id="2">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-skipping-stone.png" width="22" height="17" />
  </tile>
  <tile id="3">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-pitted-pebble.png" width="26" height="15" />
  </tile>
  <tile id="4">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-flint-litter.png" width="37" height="29" />
  </tile>
  <tile id="5">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-rouge-talus.png" width="47" height="31" />
  </tile>
  <tile id="6">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-rust-pebble.png" width="22" height="17" />
  </tile>
  <tile id="7">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-clay-chip.png" width="26" height="15" />
  </tile>
  <tile id="8">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-dune-coral.png" width="25" height="26" />
  </tile>
  <tile id="9">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-blue-coral.png" width="25" height="26" />
  </tile>
  <tile id="10">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-aqua-sprig.png" width="20" height="14" />
  </tile>
  <tile id="11">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-yellow-floret.png" width="17" height="10" />
  </tile>
  <tile id="12">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-flaky-clay.png" width="23" height="21" />
  </tile>
  <tile id="13">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-small-hardpan.png" width="30" height="26" />
  </tile>
  <tile id="14">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-broken-hardpan.png" width="52" height="52" />
  </tile>
  <tile id="15" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-wash-fingerpost" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-wash-fingerpost.png" width="64" height="64" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="28" y="56" width="8" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="16" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="dryland-caravan-board" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/dryland-caravan-board.png" width="31" height="55" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="13" y="48" width="8" height="5">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
