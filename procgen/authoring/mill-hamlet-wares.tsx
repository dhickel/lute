<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="mill-hamlet-wares" columns="0" tilewidth="131" tileheight="78" tilecount="4">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-covered-flour-stall" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-covered-flour-stall.png" width="85" height="76" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="5" y="57" width="74" height="15" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-sack-merchant" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-sack-merchant.png" width="85" height="78" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="52" width="57" height="15" />
      <object id="2" name="contact" type="round" x="63" y="63" width="19" height="11">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-measuring-table" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-measuring-table.png" width="77" height="51" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="32" width="58" height="13" />
      <object id="2" name="contact" type="foundation" x="62" y="36" width="12" height="11" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-grain-and-meal" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-grain-and-meal.png" width="131" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="44" width="56" height="14" />
      <object id="2" name="contact" type="foundation" x="65" y="44" width="59" height="14" />
      <object id="3" name="contact" type="round" x="118" y="50" width="11" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
