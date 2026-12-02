<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fable-village-lights" columns="0" tilewidth="50" tileheight="74" tilecount="7">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-hook-lantern-left" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-hook-lantern-left.png" width="43" height="74" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="16" y="65" width="6" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-hook-lantern-right" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-hook-lantern-right.png" width="43" height="74" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="21" y="65" width="6" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-low-lantern-left" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-low-lantern-left.png" width="43" height="74" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="16" y="65" width="6" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-low-lantern-right" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-low-lantern-right.png" width="43" height="74" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="21" y="65" width="6" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-double-lantern-left" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-double-lantern-left.png" width="43" height="74" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="16" y="65" width="6" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-double-lantern-right" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-double-lantern-right.png" width="43" height="74" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="21" y="65" width="6" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-chandlers-table" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-chandlers-table.png" width="50" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="53" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="45" y="53" width="3" height="8" />
    </objectgroup>
  </tile>
</tileset>
