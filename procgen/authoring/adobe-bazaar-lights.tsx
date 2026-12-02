<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="adobe-bazaar-lights" columns="0" tilewidth="29" tileheight="88" tilecount="2">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-serai-fire-column" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-serai-fire-column.png" width="28" height="88" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="2" y="73" width="23" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-copper-bowl-light" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-copper-bowl-light.png" width="29" height="66" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="2" y="51" width="23" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
