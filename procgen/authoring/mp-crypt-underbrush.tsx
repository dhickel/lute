<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="mp-crypt-underbrush" columns="0" tilewidth="54" tileheight="51" tilecount="14">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-split-flame-stand" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-split-flame-stand.png" width="18" height="43" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="3" y="33" width="12" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-amethyst-stand" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-amethyst-stand.png" width="16" height="44" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="2" y="34" width="12" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-single-book-rest" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-single-book-rest.png" width="22" height="38" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="24" width="2" height="13" />
      <object id="2" name="contact" type="foundation" x="17" y="24" width="2" height="13" />
      <object id="3" name="contact" type="foundation" x="6" y="20" width="2" height="10" />
      <object id="4" name="contact" type="foundation" x="14" y="20" width="2" height="10" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-stacked-book-rest" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-stacked-book-rest.png" width="22" height="41" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="27" width="2" height="13" />
      <object id="2" name="contact" type="foundation" x="17" y="27" width="2" height="13" />
      <object id="3" name="contact" type="foundation" x="6" y="23" width="2" height="10" />
      <object id="4" name="contact" type="foundation" x="14" y="23" width="2" height="10" />
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-fallen-book-rest" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-fallen-book-rest.png" width="48" height="25" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="11" width="29" height="4" />
      <object id="2" name="contact" type="foundation" x="26" y="3" width="6" height="11" />
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-splintered-rest" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-splintered-rest.png" width="36" height="24" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="13" y="11" width="21" height="4" />
      <object id="2" name="contact" type="foundation" x="13" y="3" width="6" height="12" />
    </objectgroup>
  </tile>
  <tile id="6">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-leaning-folios.png" width="17" height="29" />
  </tile>
  <tile id="7">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-blue-folios.png" width="16" height="17" />
  </tile>
  <tile id="8">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-heavy-folios.png" width="17" height="29" />
  </tile>
  <tile id="9" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-scattered-ransom" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-scattered-ransom.png" width="53" height="43" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="20" width="11" height="9" />
      <object id="2" name="contact" type="foundation" x="13" y="13" width="11" height="13" />
    </objectgroup>
  </tile>
  <tile id="10" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-garnet-tithe" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-garnet-tithe.png" width="54" height="45" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="29" y="23" width="12" height="8" />
      <object id="2" name="contact" type="foundation" x="40" y="22" width="10" height="10" />
    </objectgroup>
  </tile>
  <tile id="11" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-keepers-offering" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-keepers-offering.png" width="46" height="50" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="15" y="34" width="2" height="10" />
      <object id="2" name="contact" type="foundation" x="29" y="32" width="2" height="8" />
      <object id="3" name="contact" type="foundation" x="18" y="29" width="2" height="7" />
      <object id="4" name="contact" type="foundation" x="26" y="29" width="2" height="7" />
    </objectgroup>
  </tile>
  <tile id="12" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-ossuary-jars" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-ossuary-jars.png" width="40" height="28" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="1" y="16" width="7" height="5">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="8" y="10" width="9" height="7">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="15" y="17" width="8" height="5">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="13" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="mp-crypt-small-altar" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/mp-crypt-small-altar.png" width="54" height="51" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="28" width="51" height="21" />
    </objectgroup>
  </tile>
</tileset>
