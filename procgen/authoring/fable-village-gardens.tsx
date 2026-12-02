<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fable-village-gardens" columns="0" tilewidth="96" tileheight="70" tilecount="21">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-white-daisies.png" width="18" height="17" />
  </tile>
  <tile id="1">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-meadow-stars.png" width="15" height="19" />
  </tile>
  <tile id="2">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-amber-daisies.png" width="17" height="24" />
  </tile>
  <tile id="3">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-tall-saffron.png" width="22" height="32" />
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-little-gold-shrub" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-little-gold-shrub.png" width="43" height="42" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="9" y="29" width="26" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-green-herb-bed" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-green-herb-bed.png" width="43" height="47" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="8" y="33" width="27" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-short-herb-bed" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-short-herb-bed.png" width="43" height="42" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="9" y="29" width="26" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="7" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-golden-thicket" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-golden-thicket.png" width="96" height="70" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="28" width="42" height="20">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="56" y="23" width="33" height="22">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="27" y="46" width="53" height="20">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="8" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-low-gold-thicket" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-low-gold-thicket.png" width="59" height="44" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="7" y="26" width="46" height="14">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="9" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-leafy-yard-tree" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-leafy-yard-tree.png" width="48" height="59" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="5" y="38" width="38" height="17">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="10" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-plum-yard-tree" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-plum-yard-tree.png" width="48" height="59" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="5" y="38" width="38" height="17">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="11" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-orchard-stump" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-orchard-stump.png" width="55" height="49" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="10" y="24" width="33" height="17">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="12" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-feeding-trough" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-feeding-trough.png" width="56" height="44" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="26" width="52" height="14" />
    </objectgroup>
  </tile>
  <tile id="13" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-grain-crib" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-grain-crib.png" width="56" height="44" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="26" width="52" height="14" />
    </objectgroup>
  </tile>
  <tile id="14" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-herb-nursery" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-herb-nursery.png" width="50" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="53" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="45" y="53" width="3" height="8" />
    </objectgroup>
  </tile>
  <tile id="15" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-paddock-rail" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-paddock-rail.png" width="70" height="29" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="16" width="66" height="8" />
    </objectgroup>
  </tile>
  <tile id="16" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-marigold-pot" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-marigold-pot.png" width="21" height="27" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="17" width="15" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="17" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-scarlet-planter" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-scarlet-planter.png" width="27" height="31" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="21" width="18" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="18" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-bluebell-planter" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-bluebell-planter.png" width="27" height="31" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="21" width="18" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="19" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-seedling-pot" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-seedling-pot.png" width="11" height="13" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="7" width="7" height="5">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="20" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-herb-tray" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-herb-tray.png" width="26" height="19" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="9" width="21" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
