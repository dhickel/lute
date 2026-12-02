<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="timber-market-gardens" columns="0" tilewidth="87" tileheight="47" tilecount="2">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-florists-trestle" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-florists-trestle.png" width="87" height="47" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="37" width="3" height="6" />
      <object id="2" name="contact" type="foundation" x="42" y="37" width="4" height="6" />
      <object id="3" name="contact" type="foundation" x="51" y="40" width="3" height="6" />
      <object id="4" name="contact" type="foundation" x="64" y="40" width="3" height="6" />
      <object id="5" name="contact" type="foundation" x="74" y="36" width="3" height="5" />
      <object id="6" name="contact" type="foundation" x="84" y="36" width="2" height="5" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-market-lavender" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-market-lavender.png" width="59" height="45" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="33" width="3" height="6" />
      <object id="2" name="contact" type="foundation" x="15" y="33" width="3" height="6" />
      <object id="3" name="contact" type="foundation" x="21" y="28" width="3" height="6" />
      <object id="4" name="contact" type="foundation" x="34" y="28" width="3" height="6" />
      <object id="5" name="contact" type="foundation" x="42" y="37" width="3" height="6" />
      <object id="6" name="contact" type="foundation" x="54" y="37" width="3" height="6" />
    </objectgroup>
  </tile>
</tileset>
