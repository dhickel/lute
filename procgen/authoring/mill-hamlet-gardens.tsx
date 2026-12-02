<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="mill-hamlet-gardens" columns="0" tilewidth="85" tileheight="43" tilecount="1">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-cottage-plant-bench" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-cottage-plant-bench.png" width="85" height="43" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="9" y="24" width="30" height="6" />
      <object id="2" name="contact" type="foundation" x="48" y="25" width="4" height="5" />
      <object id="3" name="contact" type="foundation" x="60" y="25" width="3" height="5" />
      <object id="4" name="contact" type="foundation" x="68" y="36" width="4" height="5" />
      <object id="5" name="contact" type="foundation" x="80" y="36" width="3" height="5" />
    </objectgroup>
  </tile>
</tileset>
