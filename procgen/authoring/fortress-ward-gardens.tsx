<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fortress-ward-gardens" columns="0" tilewidth="59" tileheight="38" tilecount="1">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-court-planters" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-court-planters.png" width="59" height="38" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="32" width="3" height="5" />
      <object id="2" name="contact" type="foundation" x="15" y="32" width="3" height="5" />
      <object id="3" name="contact" type="foundation" x="22" y="32" width="3" height="5" />
      <object id="4" name="contact" type="foundation" x="35" y="32" width="3" height="5" />
      <object id="5" name="contact" type="foundation" x="41" y="29" width="3" height="5" />
      <object id="6" name="contact" type="foundation" x="54" y="29" width="3" height="5" />
    </objectgroup>
  </tile>
</tileset>
