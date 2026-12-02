<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="harbor-settlement-fronts" columns="0" tilewidth="218" tileheight="270" tilecount="6">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-ferrymans-gable" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="37" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-ferrymans-gable.png" width="114" height="135" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="7" y="86" width="84" height="45" />
      <object id="2" name="contact" type="round" x="92" y="118" width="17" height="14">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-wharf-tally-house" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="40" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-wharf-tally-house.png" width="154" height="217" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="10" y="150" width="129" height="64" />
    </objectgroup>
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-blue-sail-loft" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="80" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-blue-sail-loft.png" width="218" height="217" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="11" y="154" width="191" height="58" />
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-chandlers-shop" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="105" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-chandlers-shop.png" width="154" height="153" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="10" y="95" width="129" height="55" />
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-tidal-warehouse" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="58" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-tidal-warehouse.png" width="215" height="239" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="12" y="169" width="96" height="64" />
      <object id="2" name="contact" type="foundation" x="108" y="181" width="89" height="45" />
    </objectgroup>
  </tile>
  <tile id="5" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-port-inspectors-house" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="2" type="int" />
      <property name="streetSide" value="s" />
      <property name="doorOffsetPx" value="81" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-port-inspectors-house.png" width="178" height="270" />
    <objectgroup draworder="index">
      <object id="1" name="foundation" type="foundation" x="4" y="174" width="150" height="91" />
    </objectgroup>
  </tile>
</tileset>
