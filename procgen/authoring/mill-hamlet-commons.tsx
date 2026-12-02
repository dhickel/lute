<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="mill-hamlet-commons" columns="0" tilewidth="74" tileheight="61" tilecount="1">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mill-hamlet-grain-sampling-desk" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mill-hamlet-grain-sampling-desk.png" width="74" height="61" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="44" width="58" height="12" />
      <object id="2" name="contact" type="foundation" x="60" y="46" width="12" height="12" />
    </objectgroup>
  </tile>
</tileset>
