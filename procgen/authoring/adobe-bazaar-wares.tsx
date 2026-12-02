<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="adobe-bazaar-wares" columns="0" tilewidth="92" tileheight="93" tilecount="4">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-scarlet-drapers" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-scarlet-drapers.png" width="81" height="92" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="80" width="3" height="10" />
      <object id="2" name="contact" type="foundation" x="25" y="80" width="4" height="10" />
      <object id="3" name="contact" type="foundation" x="32" y="80" width="4" height="10" />
      <object id="4" name="contact" type="foundation" x="74" y="80" width="4" height="10" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-sage-apothecary" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-sage-apothecary.png" width="81" height="93" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="81" width="3" height="10" />
      <object id="2" name="contact" type="foundation" x="25" y="81" width="4" height="10" />
      <object id="3" name="contact" type="foundation" x="32" y="81" width="4" height="10" />
      <object id="4" name="contact" type="foundation" x="74" y="81" width="4" height="10" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-rug-merchant" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-rug-merchant.png" width="92" height="92" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="6" y="38" width="5" height="5" />
      <object id="2" name="contact" type="foundation" x="29" y="38" width="5" height="5" />
      <object id="3" name="contact" type="foundation" x="38" y="38" width="5" height="5" />
      <object id="4" name="contact" type="foundation" x="78" y="38" width="5" height="5" />
      <object id="5" name="contact" type="round" x="73" y="44" width="16" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-tea-service" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-tea-service.png" width="81" height="52" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="40" width="4" height="10" />
      <object id="2" name="contact" type="foundation" x="25" y="40" width="4" height="10" />
      <object id="3" name="contact" type="foundation" x="32" y="40" width="4" height="10" />
      <object id="4" name="contact" type="foundation" x="74" y="40" width="4" height="10" />
    </objectgroup>
  </tile>
</tileset>
