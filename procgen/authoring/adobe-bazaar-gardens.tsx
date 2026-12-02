<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="adobe-bazaar-gardens" columns="0" tilewidth="74" tileheight="36" tilecount="1">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-water-garden" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-water-garden.png" width="74" height="36" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="19" width="16" height="9">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="24" y="13" width="14" height="11">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="42" y="23" width="15" height="9">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="58" y="17" width="14" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
