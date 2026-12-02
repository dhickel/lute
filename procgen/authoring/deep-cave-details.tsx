<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="deep-cave-details" columns="0" tilewidth="29" tileheight="46" tilecount="19">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-green-sporeling.png" width="13" height="14" />
  </tile>
  <tile id="1">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-slender-stem.png" width="7" height="19" />
  </tile>
  <tile id="2">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-ivory-button.png" width="18" height="19" />
  </tile>
  <tile id="3">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-ivory-bonnet.png" width="21" height="26" />
  </tile>
  <tile id="4">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-ivory-pin.png" width="12" height="12" />
  </tile>
  <tile id="5">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-ochre-sporeling.png" width="13" height="14" />
  </tile>
  <tile id="6">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-honey-button.png" width="18" height="19" />
  </tile>
  <tile id="7">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-amber-bonnet.png" width="21" height="26" />
  </tile>
  <tile id="8">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-sulphur-pin.png" width="12" height="12" />
  </tile>
  <tile id="9">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-moss-islets.png" width="25" height="20" />
  </tile>
  <tile id="10">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-splintered-moss.png" width="27" height="23" />
  </tile>
  <tile id="11">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-moss-scabs.png" width="27" height="28" />
  </tile>
  <tile id="12">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-cave-lichen.png" width="26" height="24" />
  </tile>
  <tile id="13">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-moss-pair.png" width="29" height="27" />
  </tile>
  <tile id="14">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-moss-splinters.png" width="23" height="22" />
  </tile>
  <tile id="15" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="deep-cave-extinguished-lamp" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-extinguished-lamp.png" width="20" height="30" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="18" width="10" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="16" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="deep-cave-foxglow-lamp" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-foxglow-lamp.png" width="20" height="43" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="31" width="10" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="17" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="deep-cave-ember-lamp" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-ember-lamp.png" width="20" height="46" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="34" width="10" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="18" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="deep-cave-icefire-lamp" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/deep-cave-icefire-lamp.png" width="20" height="46" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="34" width="10" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
