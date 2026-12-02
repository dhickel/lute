<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="wilderness-camp-firepits" columns="0" tilewidth="32" tileheight="32" tilecount="5">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="wilderness-camp-spent-fire-ring" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/wilderness-camp-spent-fire-ring.png" width="32" height="25" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="4" width="28" height="18">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="wilderness-camp-laid-firewood" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/wilderness-camp-laid-firewood.png" width="32" height="25" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="4" width="28" height="18">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="wilderness-camp-banked-embers" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/wilderness-camp-banked-embers.png" width="32" height="25" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="4" width="28" height="18">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="wilderness-camp-amber-campfire" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/wilderness-camp-amber-campfire.png" width="32" height="32" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="11" width="28" height="18">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="wilderness-camp-rose-campfire" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/wilderness-camp-rose-campfire.png" width="32" height="32" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="11" width="28" height="18">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
