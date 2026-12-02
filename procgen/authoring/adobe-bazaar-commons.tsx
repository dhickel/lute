<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="adobe-bazaar-commons" columns="0" tilewidth="167" tileheight="110" tilecount="4">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-market-well" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-market-well.png" width="67" height="70" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="13" y="47" width="48" height="17" />
      <object id="2" name="contact" type="foundation" x="8" y="40" width="10" height="15" />
      <object id="3" name="contact" type="foundation" x="53" y="32" width="9" height="17" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-courtyard-plinth" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-courtyard-plinth.png" width="89" height="89" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="63" width="75" height="23" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-scribes-arcade" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-scribes-arcade.png" width="167" height="110" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="1" y="89" width="36" height="19">
        <ellipse />
      </object>
      <object id="2" name="contact" type="pillar" x="122" y="89" width="36" height="19">
        <ellipse />
      </object>
      <object id="3" name="contact" type="foundation" x="3" y="97" width="157" height="11" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-spice-court-bench" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-spice-court-bench.png" width="143" height="38" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="1" y="25" width="17" height="10" />
      <object id="2" name="contact" type="foundation" x="59" y="25" width="17" height="10" />
      <object id="3" name="contact" type="foundation" x="119" y="25" width="18" height="10" />
    </objectgroup>
  </tile>
</tileset>
