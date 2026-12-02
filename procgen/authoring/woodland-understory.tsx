<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="woodland-understory" tilewidth="176" tileheight="288" tilecount="7" columns="0" objectalignment="bottomleft">
  <grid orientation="orthogonal" width="32" height="32" />
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="woodland-ash" />
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="8" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/woodland-ash.png" width="160" height="256" />
    <objectgroup>
      <object id="1" name="roots" type="tree" x="51" y="213" width="59" height="31">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="woodland-snag" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="8" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/woodland-snag.png" width="160" height="288" />
    <objectgroup>
      <object id="1" name="roots" type="tree" x="42" y="242" width="73" height="33">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="woodland-beech" />
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="8" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/woodland-beech.png" width="160" height="224" />
    <objectgroup>
      <object id="1" name="roots" type="tree" x="45" y="178" width="71" height="33">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="7" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="woodland-stump" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="4" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/woodland-stump.png" width="176" height="160" />
    <objectgroup>
      <object id="1" name="bole" type="tree" x="12" y="96" width="150" height="49">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="9">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="2" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/woodland-wood-sorrel.png" width="32" height="32" />
  </tile>
  <tile id="12">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="2" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/woodland-fiddleheads.png" width="32" height="32" />
  </tile>
  <tile id="14">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="4" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/woodland-berry-sprig.png" width="32" height="32" />
  </tile>
</tileset>
