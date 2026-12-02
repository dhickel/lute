<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="mill-hamlet-workyards" columns="0" tilewidth="96" tileheight="79" tilecount="6">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-grain-weigh-beam" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-grain-weigh-beam.png" width="85" height="79" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="61" width="7" height="14" />
      <object id="2" name="contact" type="foundation" x="74" y="61" width="7" height="14" />
      <object id="3" name="contact" type="round" x="48" y="60" width="20" height="13">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="65" y="64" width="15" height="11">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-corn-drying-rack" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-corn-drying-rack.png" width="64" height="75" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="56" width="58" height="15" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-gearwrights-yard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-gearwrights-yard.png" width="90" height="67" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="41" width="22" height="16">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="30" y="41" width="21" height="17">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="47" y="30" width="23" height="19">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="61" y="43" width="27" height="19">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-runner-stones" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-runner-stones.png" width="93" height="51" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="22" width="32" height="18">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="33" y="28" width="28" height="15">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="56" y="32" width="34" height="15">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-loading-yard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-loading-yard.png" width="96" height="78" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="48" width="39" height="15" />
      <object id="2" name="contact" type="foundation" x="49" y="44" width="15" height="10" />
      <object id="3" name="contact" type="round" x="66" y="60" width="13" height="10">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="80" y="64" width="13" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-bundled-sheaves" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-bundled-sheaves.png" width="74" height="47" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="29" width="24" height="12">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="23" y="34" width="27" height="10">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="48" y="30" width="24" height="11">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
