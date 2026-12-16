
// Call the dataTables jQuery plugin

document.getElementById('NoProduct').style.display = 'flex';

var firestore = firebase.firestore();
var database = firebase.database();
const messaging = firebase.messaging();

var RenderTableBody = document.getElementById('RenderTableBody');
var paginationindex = 0;
var tempcollection = [];
var originalcollection = [];
var pagestatus = 0;
var lastVisible = null;// Base query
var SerNo = 0;
var sizePriority = 0;
// Base query
var BannerQuery = firebase.firestore().collection("BannerCategory").orderBy("prNo", "asc");


getAllBanners();
function getAllBanners() {
    firebase.firestore().collection("BannerCategory").get().then((querySnap) => {
        sizePriority = querySnap.size;
    })
    console.log(sizePriority)
    paginationindex = 0;
    tempcollection = [];
    originalcollection = [];
    pagestatus = 0;
    SerNo = 0;
    lastVisible = null;
    $("#RenderTableBody").html('');
    BannerQuery.limit(10).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.docs.length - 1];
        querySnapshot.forEach((doc) => {
            tempcollection.push({
                id: doc.id,
                SerNo: ++SerNo,
                ...doc.data()
            });
        });
    }).then(() => {
        originalcollection[pagestatus] = tempcollection;
        renderTable(originalcollection, pagestatus);
        if (originalcollection.length <= 0) {
            document.getElementById('UserListTable').style.display = "none";
            document.getElementById('NoProduct').style.display = "flex";
            document.getElementById('previous').classList.add('d-none');
            document.getElementById('next').classList.add('d-none');
        } else {
            document.getElementById('UserListTable').style.display = "block";
            document.getElementById('NoProduct').style.display = "none";
            document.getElementById('previous').classList.remove('d-none');
            document.getElementById('next').classList.remove('d-none');
        }
    })
}

function renderTable(originalcollection, currentStatus) {
    originalcollection[currentStatus].forEach((data) => {
        $("#RenderTableBody").append(`
            <tr id="${data.id}-banner">
                <th style="cursor:pointer">${data.prNo}</th>
                <th>${data.name}</th>
                <th>
                    <button type="button" class="btn btn-info border-0 btn-sm shadow-none" data-toggle="modal" data-target="#editBannerDetails" onclick="editbannerDoc('${data.id}')" >
                        <i class="fa-solid fa-pen "></i>
                    </button>
                    <button type="button" class="btn btn-danger border-0 btn-sm shadow-none" onclick="deleteDocument('${data.id}')">
                        <i class="fa-solid fa-trash "></i>
                    </button>
                </th>
            </tr>
        `);
    })
}
var BannerDocID;
function editbannerDoc(id) {
    console.log(sizePriority)
    var bannerName = document.getElementById('bannerNameEdit');
    BannerDocID = id;
    firebase.firestore().collection("BannerCategory").doc(id).get().then((doc) => {
        bannerName.value = doc.data().name;

    })
}

function handleToEditBanner() {
    console.log(BannerDocID)
    var bannerName = document.getElementById('bannerNameEdit');
    if (bannerName.value) {
        document.getElementById('handleToEditBanner').innerHTML = '<i class="fa-solid fa-spinner fa-spin "></i>';
        firebase.firestore().collection('BannerCategory').doc(BannerDocID).update({
            name: bannerName.value,
        }).then(() => {
            swal("successfully", "Data updated successfully", "success").then(() => {
                bannerName.value = '';
                document.getElementById('handleToEditBanner').innerHTML = 'Update Banner';
                $("#editBannerDetails").modal('hide');
                getAllBanners();
            })
        })
    } else {
        swal("Please enter Banner Name");
    }
}

var NextBt = document.getElementById("next");
var PrevBt = document.getElementById("previous");

function nextPage() {
    tempcollection = [];

    console.log(pagestatus)

    if (pagestatus === paginationindex) {
        paginationindex++;
        pagestatus++;

        BannerQuery.startAfter(lastVisible).limit(10)
            .get().then((querySnapshot) => {
                querySnap = querySnapshot.size
                if (querySnapshot.size === 0) {
                    NextBt.disabled = true;
                    swal("There is no data is available")
                }
                else {
                    RenderTableBody.innerHTML = '';
                    lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                    querySnapshot.forEach((doc) => {
                        tempcollection.push({
                            id: doc.id,
                            ...doc.data()
                        });

                    });
                    orginalcollection[pagestatus] = tempcollection;
                    renderTable(originalcollection, pagestatus);
                }
            })
        console.log(pagestatus)

    }
    else {
        if (orginalcollection.length - 1 !== pagestatus) {
            RenderTableBody.innerHTML = '';
            pagestatus++;
            renderTable(originalcollection, pagestatus + 1);
            NextBt.disabled = false;
        }
        else {
            NextBt.disabled = true;
            swal("There is no data is available")
        }
        console.log(pagestatus)


    }
    PrevBt.disabled = false;
}


function previousPage() {

    NextBt.disabled = false;
    if (pagestatus > 0) {
        RenderTableBody.innerHTML = '';
        pagestatus--;
        renderTable(originalcollection, pagestatus);
        if (originalcollection.length === 1 && pagestatus === 0) {
            NextBt.disabled = true;
        } else {
            NextBt.disabled = false;
        }
    }

    if (pagestatus === 0) {
        PrevBt.disabled = true;
    }

};



function handleToAddBanner() {
    var bannerName = document.getElementById('bannerName');

    if (bannerName.value) {
        document.getElementById('handleToAddBanner').innerHTML = '<i class="fa-solid fa-spinner fa-spin "></i>';
        firebase.firestore().collection('BannerCategory').add({
            name: bannerName.value,
            prNo: sizePriority + 1,
            date: firebase.firestore.Timestamp.fromDate(new Date()).toDate()
        }).then(() => {
            swal("successfully", "Data added successfully", "success").then(() => {
                bannerName.value = '';
                document.getElementById('handleToAddBanner').innerHTML = 'Add Banner';
                $("#addBannerDetails").modal('hide');
                getAllBanners();
            })
        })
    } else {
        swal("Please enter Banner Name");
    }
}

function deleteDocument(id) {
    console.log(id);

    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this Post",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firestore.collection("BannerCategory").doc(`${id}`).delete()
            .then(function () {
                let subsWrapper = document.getElementById(`${id}-banner`)
                subsWrapper.remove();
                swal("Successfull", "Post Deleted ", "success")
            }).catch(function (e) {
                console.error("Error removing document: ", e)
            })
    })
}