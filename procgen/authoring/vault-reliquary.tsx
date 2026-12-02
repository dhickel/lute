<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="vault-reliquary" tilewidth="48" tileheight="88" tilecount="5" columns="0" objectalignment="bottomleft">
  <grid orientation="orthogonal" width="32" height="32" />
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="vault-pillar" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="5" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/vault-pillar.png" width="48" height="88" />
    <objectgroup>
      <object id="1" name="plinth" type="pillar" x="8" y="68" width="31" height="13">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="vault-brazier" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="4" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/vault-brazier.png" width="32" height="64" />
    <objectgroup>
      <object id="1" name="foot" type="pillar" x="10" y="46" width="12" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="8" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="vault-lectern" />
      <property name="reserveImage" type="bool" value="true" />
      <property name="spacingPx" type="int" value="4" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/vault-lectern.png" width="32" height="52" />
    <objectgroup>
      <object id="1" name="legs" type="foundation" x="7" y="33" width="2" height="13" />
      <object id="2" name="contact" type="foundation" x="21" y="33" width="2" height="13" />
      <object id="3" name="contact" type="foundation" x="10" y="28" width="2" height="11" />
      <object id="4" name="contact" type="foundation" x="18" y="28" width="2" height="11" />
    </objectgroup>
  </tile>
  <tile id="11">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="2" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/vault-discarded-books.png" width="32" height="32" />
  </tile>
  <tile id="14">
    <properties>
      <property name="reserveImage" type="bool" value="false" />
      <property name="spacingPx" type="int" value="2" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/vault-earthenware.png" width="32" height="32" />
  </tile>
</tileset>
