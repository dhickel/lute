<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="snowy-lands-underbrush" columns="0" tilewidth="84" tileheight="61" tilecount="22">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-split-snowfall" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-split-snowfall.png" width="84" height="60" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="6" y="11" width="46" height="12">
        <ellipse />
      </object>
      <object id="2" name="contact" type="tree" x="43" y="26" width="31" height="22">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-low-fallen-trunk" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-low-fallen-trunk.png" width="74" height="35" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="6" y="11" width="59" height="13">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-ice-snag-log" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-ice-snag-log.png" width="62" height="33" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="8" y="11" width="46" height="15">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-windfall" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-windfall.png" width="74" height="32" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="7" y="9" width="58" height="15">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-rising-log" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-rising-log.png" width="47" height="44" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="4" y="26" width="16" height="11">
        <ellipse />
      </object>
      <object id="2" name="contact" type="tree" x="15" y="14" width="19" height="14">
        <ellipse />
      </object>
      <object id="3" name="contact" type="tree" x="27" y="5" width="14" height="13">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-falling-log" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-falling-log.png" width="47" height="44" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="27" y="26" width="16" height="11">
        <ellipse />
      </object>
      <object id="2" name="contact" type="tree" x="13" y="14" width="19" height="14">
        <ellipse />
      </object>
      <object id="3" name="contact" type="tree" x="6" y="5" width="14" height="13">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-snow-stump-pair" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-snow-stump-pair.png" width="55" height="39" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="5" y="24" width="17" height="11">
        <ellipse />
      </object>
      <object id="2" name="contact" type="tree" x="35" y="17" width="16" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="7" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-log-and-root-plate" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-log-and-root-plate.png" width="74" height="61" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="7" y="24" width="45" height="13">
        <ellipse />
      </object>
      <object id="2" name="contact" type="tree" x="46" y="29" width="21" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="8" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-frosted-bole" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-frosted-bole.png" width="47" height="48" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="5" y="27" width="18" height="11">
        <ellipse />
      </object>
      <object id="2" name="contact" type="tree" x="17" y="15" width="19" height="14">
        <ellipse />
      </object>
      <object id="3" name="contact" type="tree" x="29" y="6" width="13" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="9" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-uprooted-stump" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-uprooted-stump.png" width="62" height="57" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="8" y="30" width="40" height="15">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="10" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-broken-rootwad" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-broken-rootwad.png" width="62" height="57" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="8" y="30" width="40" height="15">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="11" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-winter-stool" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-winter-stool.png" width="29" height="29" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="4" y="14" width="21" height="11">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="12" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="snowy-lands-split-wood-stool" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-split-wood-stool.png" width="32" height="29" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="3" y="14" width="25" height="11">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="13">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-brown-crowberry.png" width="43" height="32" />
  </tile>
  <tile id="14">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-frosted-heath.png" width="42" height="30" />
  </tile>
  <tile id="15">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-umber-thicket.png" width="53" height="38" />
  </tile>
  <tile id="16">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-brown-brake.png" width="66" height="42" />
  </tile>
  <tile id="17">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-green-crowberry.png" width="43" height="32" />
  </tile>
  <tile id="18">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-little-juniper.png" width="32" height="26" />
  </tile>
  <tile id="19">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-juniper-mat.png" width="42" height="30" />
  </tile>
  <tile id="20">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-evergreen-heath.png" width="53" height="38" />
  </tile>
  <tile id="21">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/snowy-lands-green-brake.png" width="66" height="42" />
  </tile>
</tileset>
