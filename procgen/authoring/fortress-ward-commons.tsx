<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fortress-ward-commons" columns="0" tilewidth="160" tileheight="204" tilecount="5">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-muster-standard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-muster-standard.png" width="120" height="105" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="2" y="86" width="17" height="16">
        <ellipse />
      </object>
      <object id="2" name="contact" type="pillar" x="101" y="86" width="17" height="16">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-wall-watch-bastion" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-wall-watch-bastion.png" width="160" height="204" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="147" width="156" height="54" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-red-watch-turret" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-red-watch-turret.png" width="62" height="202" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="6" y="176" width="49" height="23">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-oathstone-court" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-oathstone-court.png" width="107" height="82" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="52" width="22" height="25" />
      <object id="2" name="contact" type="foundation" x="27" y="49" width="53" height="21" />
      <object id="3" name="contact" type="foundation" x="82" y="52" width="22" height="25" />
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fortress-ward-petition-desk" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fortress-ward-petition-desk.png" width="62" height="44" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="30" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="42" y="30" width="3" height="8" />
      <object id="3" name="contact" type="foundation" x="47" y="33" width="3" height="9" />
      <object id="4" name="contact" type="foundation" x="55" y="33" width="3" height="9" />
    </objectgroup>
  </tile>
</tileset>
