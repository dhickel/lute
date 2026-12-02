<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="harbor-settlement-commons" columns="0" tilewidth="61" tileheight="98" tilecount="2">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-pilot-marker" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-pilot-marker.png" width="50" height="98" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="3" y="76" width="32" height="17">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="38" y="86" width="10" height="7">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-shipping-desk" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-shipping-desk.png" width="61" height="52" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="38" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="42" y="38" width="3" height="8" />
      <object id="3" name="contact" type="foundation" x="47" y="41" width="3" height="9" />
      <object id="4" name="contact" type="foundation" x="55" y="41" width="3" height="9" />
    </objectgroup>
  </tile>
</tileset>
