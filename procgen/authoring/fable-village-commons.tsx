<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fable-village-commons" columns="0" tilewidth="90" tileheight="83" tilecount="12">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-water-vat" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-water-vat.png" width="54" height="66" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="45" width="44" height="19">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-ladder-vat" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-ladder-vat.png" width="54" height="83" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="62" width="44" height="19">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-village-windlass" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-village-windlass.png" width="62" height="52" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="6" y="24" width="42" height="25">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-low-stone-well" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-low-stone-well.png" width="52" height="48" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="4" y="21" width="41" height="24">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-broken-windlass" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-broken-windlass.png" width="55" height="59" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="29" width="44" height="24">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-crossroads-sign" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-crossroads-sign.png" width="32" height="45" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="13" y="36" width="5" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-posting-board" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-posting-board.png" width="64" height="50" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="5" y="35" width="5" height="13" />
      <object id="2" name="contact" type="foundation" x="56" y="35" width="5" height="13" />
    </objectgroup>
  </tile>
  <tile id="7" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-yard-board" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-yard-board.png" width="64" height="50" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="5" y="35" width="5" height="13" />
      <object id="2" name="contact" type="foundation" x="56" y="35" width="5" height="13" />
    </objectgroup>
  </tile>
  <tile id="8" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-round-common-table" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-round-common-table.png" width="42" height="34" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="22" width="4" height="10" />
      <object id="2" name="contact" type="foundation" x="34" y="22" width="4" height="10" />
    </objectgroup>
  </tile>
  <tile id="9" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-market-trestle" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-market-trestle.png" width="50" height="45" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="35" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="45" y="35" width="3" height="8" />
    </objectgroup>
  </tile>
  <tile id="10" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-washday-yard" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-washday-yard.png" width="90" height="58" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="16" y="42" width="29" height="12">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="48" y="43" width="20" height="10">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="69" y="45" width="12" height="9">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="5" y="43" width="6" height="11">
        <ellipse />
      </object>
      <object id="5" name="contact" type="round" x="79" y="43" width="6" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="11" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-festival-counter" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-festival-counter.png" width="90" height="58" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="17" y="43" width="50" height="11" />
      <object id="2" name="contact" type="round" x="5" y="44" width="6" height="10">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="79" y="44" width="6" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
