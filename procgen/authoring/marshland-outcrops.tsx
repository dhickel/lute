<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="marshland-outcrops" columns="0" tilewidth="191" tileheight="228" tilecount="14">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-y-shaped-crag" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-y-shaped-crag.png" width="191" height="170" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="8" y="75" width="46" height="31" />
      <object id="2" name="contact" type="foundation" x="46" y="123" width="66" height="32" />
      <object id="3" name="contact" type="foundation" x="91" y="94" width="40" height="32" />
      <object id="4" name="contact" type="foundation" x="131" y="66" width="52" height="26" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-twin-basalt" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-twin-basalt.png" width="64" height="88" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="5" y="60" width="26" height="15">
        <ellipse />
      </object>
      <object id="2" name="contact" type="pillar" x="33" y="68" width="25" height="16">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-lichen-tooth" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-lichen-tooth.png" width="63" height="74" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="45" width="23" height="17" />
      <object id="2" name="contact" type="foundation" x="27" y="53" width="31" height="14" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-raked-dyke" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-raked-dyke.png" width="124" height="108" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="5" y="43" width="35" height="22" />
      <object id="2" name="contact" type="foundation" x="32" y="63" width="38" height="20" />
      <object id="3" name="contact" type="foundation" x="66" y="85" width="52" height="17" />
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-crescent-dyke" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-crescent-dyke.png" width="146" height="108" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="5" y="73" width="40" height="20" />
      <object id="2" name="contact" type="foundation" x="44" y="85" width="42" height="16" />
      <object id="3" name="contact" type="foundation" x="86" y="46" width="51" height="23" />
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-cleft-stack" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-cleft-stack.png" width="94" height="116" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="5" y="61" width="30" height="21" />
      <object id="2" name="contact" type="foundation" x="26" y="91" width="56" height="18" />
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-crag-pocket" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-crag-pocket.png" width="115" height="109" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="7" y="57" width="33" height="25" />
      <object id="2" name="contact" type="foundation" x="32" y="83" width="43" height="19" />
      <object id="3" name="contact" type="foundation" x="72" y="67" width="35" height="21" />
    </objectgroup>
  </tile>
  <tile id="7" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-broad-pillar" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-broad-pillar.png" width="92" height="118" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="pillar" x="6" y="76" width="29" height="18">
        <ellipse />
      </object>
      <object id="2" name="contact" type="pillar" x="31" y="95" width="37" height="16">
        <ellipse />
      </object>
      <object id="3" name="contact" type="pillar" x="61" y="72" width="24" height="20">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="8" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-bog-tooth" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-bog-tooth.png" width="73" height="82" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="7" y="51" width="34" height="16" />
      <object id="2" name="contact" type="foundation" x="40" y="61" width="26" height="14" />
    </objectgroup>
  </tile>
  <tile id="9" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-capped-tor" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-capped-tor.png" width="121" height="127" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="6" y="74" width="43" height="29" />
      <object id="2" name="contact" type="foundation" x="43" y="100" width="43" height="19" />
      <object id="3" name="contact" type="foundation" x="86" y="84" width="28" height="21" />
    </objectgroup>
  </tile>
  <tile id="10" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-high-fen-spire" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-high-fen-spire.png" width="182" height="228" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="4" y="125" width="39" height="29">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="27" y="141" width="35" height="30">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="38" y="154" width="39" height="35">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="48" y="173" width="43" height="35">
        <ellipse />
      </object>
      <object id="5" name="contact" type="round" x="76" y="189" width="43" height="36">
        <ellipse />
      </object>
      <object id="6" name="contact" type="round" x="105" y="180" width="42" height="37">
        <ellipse />
      </object>
      <object id="7" name="contact" type="round" x="130" y="151" width="27" height="39">
        <ellipse />
      </object>
      <object id="8" name="contact" type="round" x="126" y="113" width="32" height="48">
        <ellipse />
      </object>
      <object id="9" name="contact" type="round" x="143" y="99" width="32" height="24">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="11" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-leaning-outcrop" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-leaning-outcrop.png" width="113" height="150" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="7" y="108" width="38" height="25" />
      <object id="2" name="contact" type="foundation" x="36" y="124" width="41" height="18" />
      <object id="3" name="contact" type="foundation" x="76" y="46" width="30" height="32" />
    </objectgroup>
  </tile>
  <tile id="12" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-east-fen-spire" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-east-fen-spire.png" width="182" height="228" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="139" y="125" width="39" height="29">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="120" y="141" width="35" height="30">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="105" y="154" width="39" height="35">
        <ellipse />
      </object>
      <object id="4" name="contact" type="round" x="91" y="173" width="43" height="35">
        <ellipse />
      </object>
      <object id="5" name="contact" type="round" x="63" y="189" width="43" height="36">
        <ellipse />
      </object>
      <object id="6" name="contact" type="round" x="35" y="180" width="42" height="37">
        <ellipse />
      </object>
      <object id="7" name="contact" type="round" x="25" y="151" width="27" height="39">
        <ellipse />
      </object>
      <object id="8" name="contact" type="round" x="24" y="113" width="32" height="48">
        <ellipse />
      </object>
      <object id="9" name="contact" type="round" x="7" y="99" width="32" height="24">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="13" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="marshland-east-leaning-outcrop" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/marshland-east-leaning-outcrop.png" width="113" height="150" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="68" y="108" width="38" height="25" />
      <object id="2" name="contact" type="foundation" x="36" y="124" width="41" height="18" />
      <object id="3" name="contact" type="foundation" x="7" y="46" width="30" height="32" />
    </objectgroup>
  </tile>
</tileset>
