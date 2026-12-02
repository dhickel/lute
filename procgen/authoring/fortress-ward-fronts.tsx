<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fortress-ward-fronts" columns="0" tilewidth="282" tileheight="352" tilecount="6">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-postern-lodge" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="32" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-postern-lodge.png" width="82" height="151" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="2" y="94" width="60" height="55" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-toll-counting-house" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="80" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-toll-counting-house.png" width="178" height="287" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="2" y="217" width="155" height="42" />
      <object id="2" name="contact" type="foundation" x="25" y="254" width="107" height="17" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-blue-chapter-house" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="80" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-blue-chapter-house.png" width="178" height="352" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="2" y="221" width="156" height="123" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-ward-audience-hall" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="135" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-ward-audience-hall.png" width="282" height="320" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="9" y="237" width="257" height="80" />
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-emerald-bailiff-keep" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="89" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-emerald-bailiff-keep.png" width="194" height="328" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="5" y="218" width="169" height="107" />
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-twin-drum-gate" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="131" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-twin-drum-gate.png" width="271" height="205" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="47" y="142" width="173" height="56" />
      <object id="2" name="contact" type="pillar" x="6" y="165" width="51" height="35">
        <ellipse />
      </object>
      <object id="3" name="contact" type="pillar" x="216" y="165" width="48" height="35">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
