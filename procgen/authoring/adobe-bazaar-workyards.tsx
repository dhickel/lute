<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="adobe-bazaar-workyards" columns="0" tilewidth="164" tileheight="107" tilecount="3">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-potters-yard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-potters-yard.png" width="82" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="15" y="38" width="49" height="14" />
      <object id="2" name="contact" type="round" x="2" y="46" width="14" height="11">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="15" y="50" width="15" height="8">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="49" y="50" width="16" height="9">
        <ellipse />
      </object>
      <object id="5" name="contact" type="round" x="64" y="47" width="15" height="12">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-spice-crates" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-spice-crates.png" width="75" height="66" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="29" width="30" height="17" />
      <object id="2" name="contact" type="foundation" x="36" y="41" width="18" height="15" />
      <object id="3" name="contact" type="foundation" x="54" y="49" width="18" height="13" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="adobe-bazaar-weavers-drying-line" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/adobe-bazaar-weavers-drying-line.png" width="164" height="107" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="1" y="78" width="36" height="24">
        <ellipse />
      </object>
      <object id="2" name="contact" type="pillar" x="119" y="78" width="37" height="24">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
