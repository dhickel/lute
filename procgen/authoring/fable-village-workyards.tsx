<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="fable-village-workyards" columns="0" tilewidth="344" tileheight="288" tilecount="35">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-bale-shelter" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-bale-shelter.png" width="145" height="135" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="16" y="122" width="8" height="10" />
      <object id="2" name="contact" type="foundation" x="122" y="122" width="8" height="10" />
      <object id="3" name="contact" type="foundation" x="29" y="113" width="25" height="12" />
      <object id="4" name="contact" type="foundation" x="59" y="98" width="16" height="10" />
      <object id="5" name="contact" type="round" x="74" y="107" width="14" height="9">
        <ellipse />
      </object>
      <object id="6" name="contact" type="round" x="1" y="115" width="15" height="7">
        <ellipse />
      </object>
      <object id="7" name="contact" type="round" x="91" y="121" width="12" height="9">
        <ellipse />
      </object>
      <object id="8" name="contact" type="round" x="101" y="122" width="12" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-threshing-barn" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-threshing-barn.png" width="276" height="288" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="62" y="198" width="119" height="56" />
      <object id="2" name="contact" type="foundation" x="182" y="239" width="80" height="34" />
      <object id="3" name="contact" type="foundation" x="12" y="204" width="45" height="49" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-fuel-shelter" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-fuel-shelter.png" width="117" height="135" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="12" y="103" width="12" height="28" />
      <object id="2" name="contact" type="foundation" x="27" y="99" width="44" height="18" />
      <object id="3" name="contact" type="foundation" x="91" y="107" width="8" height="23" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-crated-byre" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-crated-byre.png" width="143" height="174" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="14" y="135" width="8" height="24" />
      <object id="2" name="contact" type="foundation" x="37" y="138" width="47" height="26" />
      <object id="3" name="contact" type="foundation" x="91" y="134" width="27" height="22" />
      <object id="4" name="contact" type="foundation" x="119" y="137" width="9" height="22" />
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-wainshed-range" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-wainshed-range.png" width="344" height="266" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="11" y="202" width="109" height="52" />
      <object id="2" name="contact" type="foundation" x="129" y="218" width="61" height="32" />
      <object id="3" name="contact" type="foundation" x="194" y="142" width="86" height="43" />
      <object id="4" name="contact" type="foundation" x="309" y="180" width="13" height="19" />
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-plank-stock" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-plank-stock.png" width="64" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="43" width="28" height="17" />
      <object id="2" name="contact" type="foundation" x="31" y="34" width="30" height="17" />
    </objectgroup>
  </tile>
  <tile id="6" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-cordwood" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-cordwood.png" width="61" height="43" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="14" width="24" height="15">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="17" y="24" width="26" height="14">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="35" y="11" width="23" height="14">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="7" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-hewn-beams" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-hewn-beams.png" width="61" height="38" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="6" y="24" width="18" height="8">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="18" y="25" width="21" height="10">
        <ellipse />
      </object>
      <object id="3" name="contact" type="round" x="35" y="10" width="21" height="15">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="8" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-timber-rick" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-timber-rick.png" width="50" height="57" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="36" width="43" height="17" />
    </objectgroup>
  </tile>
  <tile id="9" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-piled-billets" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-piled-billets.png" width="48" height="42" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="21" width="43" height="17" />
    </objectgroup>
  </tile>
  <tile id="10" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-chopping-round" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-chopping-round.png" width="17" height="19" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="tree" x="3" y="11" width="11" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="11" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-split-kindling" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-split-kindling.png" width="36" height="34" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="21" width="29" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="12" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-sawn-boards" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-sawn-boards.png" width="57" height="39" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="25" width="51" height="11" />
    </objectgroup>
  </tile>
  <tile id="13" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-standing-sheaf" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-standing-sheaf.png" width="26" height="33" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="3" y="20" width="19" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="14" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-straw-bundle" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-straw-bundle.png" width="27" height="19" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="2" y="7" width="22" height="9">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="15" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-offcut-vat" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-offcut-vat.png" width="57" height="62" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="5" y="38" width="42" height="18">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="16" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-hoop-parts-bin" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-hoop-parts-bin.png" width="56" height="72" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="6" y="46" width="42" height="20">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="17" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-crossbuck-saw" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-crossbuck-saw.png" width="36" height="55" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="9" y="45" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="18" y="45" width="3" height="8" />
    </objectgroup>
  </tile>
  <tile id="18" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-loaded-crossbuck" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-loaded-crossbuck.png" width="23" height="55" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="44" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="14" y="44" width="3" height="8" />
    </objectgroup>
  </tile>
  <tile id="19" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-empty-crossbuck" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-empty-crossbuck.png" width="20" height="55" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="3" y="44" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="14" y="44" width="3" height="8" />
    </objectgroup>
  </tile>
  <tile id="20" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-barrow-frame" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-barrow-frame.png" width="42" height="33" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="4" y="25" width="7" height="6">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="26" y="15" width="7" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="21" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-straw-barrow" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-straw-barrow.png" width="42" height="33" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="4" y="25" width="7" height="6">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="26" y="15" width="7" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="22" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-rubble-barrow" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-rubble-barrow.png" width="42" height="33" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="31" y="25" width="7" height="6">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="9" y="15" width="7" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="23" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-wood-barrow" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-wood-barrow.png" width="42" height="36" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="31" y="28" width="7" height="6">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="9" y="18" width="7" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="24" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-lumber-wain" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-lumber-wain.png" width="95" height="57" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="43" y="46" width="12" height="6">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="19" y="32" width="11" height="6">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="25" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-grain-dray" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-grain-dray.png" width="95" height="75" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="8" y="49" width="12" height="5">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="39" y="54" width="7" height="5">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="26" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-barrel-dray" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-barrel-dray.png" width="93" height="60" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="65" y="50" width="13" height="6">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="8" y="49" width="8" height="5">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="27" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-broken-axle" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-broken-axle.png" width="73" height="43" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="11" y="34" width="12" height="5">
        <ellipse />
      </object>
      <object id="2" name="contact" type="foundation" x="27" y="34" width="40" height="5" />
    </objectgroup>
  </tile>
  <tile id="28" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-wrecked-barrow" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-wrecked-barrow.png" width="35" height="22" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="9" y="16" width="7" height="5">
        <ellipse />
      </object>
      <object id="2" name="contact" type="foundation" x="1" y="15" width="6" height="3" />
      <object id="3" name="contact" type="foundation" x="21" y="14" width="6" height="3" />
    </objectgroup>
  </tile>
  <tile id="29" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-brick-charcoal-grate" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-brick-charcoal-grate.png" width="64" height="64" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="37" width="56" height="21" />
    </objectgroup>
  </tile>
  <tile id="30" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-tall-bake-oven" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-tall-bake-oven.png" width="64" height="96" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="68" width="56" height="22" />
    </objectgroup>
  </tile>
  <tile id="31" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-tinkers-table" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-tinkers-table.png" width="50" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="53" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="45" y="53" width="3" height="8" />
    </objectgroup>
  </tile>
  <tile id="32" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-wax-dippers-bench" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-wax-dippers-bench.png" width="50" height="63" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="2" y="53" width="3" height="8" />
      <object id="2" name="contact" type="foundation" x="45" y="53" width="3" height="8" />
    </objectgroup>
  </tile>
  <tile id="33" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-courtyard-hearth" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-courtyard-hearth.png" width="64" height="90" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="6" y="64" width="51" height="21">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="34" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="fable-village-long-flue-kiln" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/fable-village-long-flue-kiln.png" width="98" height="154" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="16" y="130" width="56" height="21">
        <ellipse />
      </object>
      <object id="2" name="contact" type="round" x="72" y="140" width="22" height="10">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
</tileset>
