<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="timber-market-wares" columns="0" tilewidth="111" tileheight="135" tilecount="5">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-herb-canopy" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-herb-canopy.png" width="111" height="135" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="6" y="104" width="95" height="26" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-covered-bookstall" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-covered-bookstall.png" width="111" height="135" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="6" y="104" width="95" height="26" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-bakers-counter" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-bakers-counter.png" width="96" height="47" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="37" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="44" y="37" width="3" height="8" />
      <object id="3" name="contact" type="foundation" x="50" y="37" width="3" height="8" />
      <object id="4" name="contact" type="foundation" x="91" y="37" width="3" height="8" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-copper-kettle-stall" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-copper-kettle-stall.png" width="66" height="49" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="32" width="41" height="12" />
      <object id="2" name="contact" type="round" x="42" y="39" width="12" height="8">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="54" y="37" width="11" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="timber-market-quart-measures" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/timber-market-quart-measures.png" width="67" height="46" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="28" width="44" height="13" />
      <object id="2" name="contact" type="round" x="51" y="26" width="14" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
